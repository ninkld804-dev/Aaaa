#include "tank_physics_engine.hpp"

namespace TankPhysics {

RigidBodyState NativePhysicsSolver::integrateRK4(
    const RigidBodyState& current,
    const Vec2& netForce,
    float netTorque,
    float dt
) {
    RigidBodyState result = current;

    // Linear Acceleration: a = F / m
    const Vec2 a = (current.massKg > 0.0f) ? (netForce / current.massKg) : Vec2(0.0f, 0.0f);
    // Angular Acceleration: alpha = tau / I
    const float alpha = (current.momentOfInertia > 0.0f) ? (netTorque / current.momentOfInertia) : 0.0f;

    // --- RK4 Integration for Linear Velocity & Position ---
    // k1
    const Vec2 k1_v = a;
    const Vec2 k1_p = current.velocity;

    // k2 (dt/2)
    const Vec2 v_half1 = current.velocity + k1_v * (0.5f * dt);
    const Vec2 k2_v = a;
    const Vec2 k2_p = v_half1;

    // k3 (dt/2)
    const Vec2 v_half2 = current.velocity + k2_v * (0.5f * dt);
    const Vec2 k3_v = a;
    const Vec2 k3_p = v_half2;

    // k4 (dt)
    const Vec2 v_full = current.velocity + k3_v * dt;
    const Vec2 k4_v = a;
    const Vec2 k4_p = v_full;

    // Update Velocity and Position with weighted sum: (k1 + 2*k2 + 2*k3 + k4) / 6
    result.velocity = current.velocity + (k1_v + k2_v * 2.0f + k3_v * 2.0f + k4_v) * (dt / 6.0f);
    result.position = current.position + (k1_p + k2_p * 2.0f + k3_p * 2.0f + k4_p) * (dt / 6.0f);

    // --- Angular RK4 Integration ---
    const float k1_w = alpha;
    const float k1_theta = current.angularVelocity;

    const float w_half1 = current.angularVelocity + k1_w * (0.5f * dt);
    const float k2_w = alpha;
    const float k2_theta = w_half1;

    const float w_half2 = current.angularVelocity + k2_w * (0.5f * dt);
    const float k3_w = alpha;
    const float k3_theta = w_half2;

    const float w_full = current.angularVelocity + k3_w * dt;
    const float k4_w = alpha;
    const float k4_theta = w_full;

    result.angularVelocity = current.angularVelocity + (k1_w + k2_w * 2.0f + k3_w * 2.0f + k4_w) * (dt / 6.0f);
    result.angleRad = current.angleRad + (k1_theta + k2_theta * 2.0f + k3_theta * 2.0f + k4_theta) * (dt / 6.0f);

    return result;
}

bool NativePhysicsSolver::raycastContinuous(
    const Vec2& start,
    const Vec2& end,
    const Vec2& boxMin,
    const Vec2& boxMax,
    Vec2& outHitPoint,
    Vec2& outHitNormal
) {
    Vec2 dir = end - start;
    float tMin = 0.0f;
    float tMax = 1.0f;
    Vec2 hitNormal(0.0f, 0.0f);

    // X slab
    if (std::abs(dir.x) < 1e-7f) {
        if (start.x < boxMin.x || start.x > boxMax.x) return false;
    } else {
        float invD = 1.0f / dir.x;
        float t1 = (boxMin.x - start.x) * invD;
        float t2 = (boxMax.x - start.x) * invD;
        Vec2 n1(-1.0f, 0.0f);
        Vec2 n2(1.0f, 0.0f);
        if (t1 > t2) { std::swap(t1, t2); std::swap(n1, n2); }
        if (t1 > tMin) { tMin = t1; hitNormal = n1; }
        if (t2 < tMax) { tMax = t2; }
        if (tMin > tMax) return false;
    }

    // Y slab
    if (std::abs(dir.y) < 1e-7f) {
        if (start.y < boxMin.y || start.y > boxMax.y) return false;
    } else {
        float invD = 1.0f / dir.y;
        float t1 = (boxMin.y - start.y) * invD;
        float t2 = (boxMax.y - start.y) * invD;
        Vec2 n1(0.0f, -1.0f);
        Vec2 n2(0.0f, 1.0f);
        if (t1 > t2) { std::swap(t1, t2); std::swap(n1, n2); }
        if (t1 > tMin) { tMin = t1; hitNormal = n1; }
        if (t2 < tMax) { tMax = t2; }
        if (tMin > tMax) return false;
    }

    if (tMin >= 0.0f && tMin <= 1.0f) {
        outHitPoint = start + dir * tMin;
        outHitNormal = hitNormal;
        return true;
    }

    return false;
}

BallisticReport NativePhysicsSolver::evaluatePenetration(
    const ProjectileState& projectile,
    float targetArmorThicknessMm,
    float targetArmorAngleDeg,
    const Vec2& hitNormal
) {
    BallisticReport report{};
    report.nominalArmorMm = targetArmorThicknessMm;

    // Calculate impact angle against armor plate normal
    Vec2 projDir = projectile.velocity.normalized();
    float dotProduct = -projDir.dot(hitNormal);
    dotProduct = std::clamp(dotProduct, -1.0f, 1.0f);
    float angleOfIncidenceRad = std::acos(std::max(0.0f, dotProduct));
    float angleOfIncidenceDeg = angleOfIncidenceRad * RAD_TO_DEG;
    report.impactAngleDeg = angleOfIncidenceDeg;

    // Effective armor = Nominal / cos(theta)
    float cosAngle = std::max(0.15f, std::cos(angleOfIncidenceRad));
    float effectiveArmor = targetArmorThicknessMm / cosAngle;
    report.effectiveArmorMm = effectiveArmor;

    // Krupp & De Marre 3x Caliber Overmatch rule
    if (projectile.caliberMm >= targetArmorThicknessMm * 2.8f) {
        report.type = HitResultType::OVERMATCH_CRUSH;
        report.damageDealt = projectile.damage * 1.5f;
        report.spallDamage = projectile.damage * 0.4f;
        return report;
    }

    // Ricochet rule (> 70 degrees bounce)
    if (angleOfIncidenceDeg > 68.0f) {
        report.type = HitResultType::RICOCHET;
        report.damageDealt = projectile.damage * 0.1f;
        report.spallDamage = 0.0f;
        return report;
    }

    // Penetration Check
    if (projectile.penetrationMm >= effectiveArmor) {
        report.type = HitResultType::PENETRATED;
        report.damageDealt = projectile.damage;
        report.spallDamage = (projectile.penetrationMm - effectiveArmor) * 0.5f;
    } else {
        report.type = HitResultType::NON_PENETRATION;
        report.damageDealt = projectile.damage * 0.15f; // Minimal concussive damage
        report.spallDamage = 0.0f;
    }

    return report;
}

void NativePhysicsSolver::solveSuspension(
    RigidBodyState& tank,
    std::vector<WheelContact>& wheels,
    float (*terrainHeightFn)(float x),
    float dt
) {
    float totalSpringForceY = 0.0f;
    float totalTorque = 0.0f;
    int groundedWheels = 0;

    for (auto& wheel : wheels) {
        // Compute world position of wheel hub
        float cosA = std::cos(tank.angleRad);
        float sinA = std::sin(tank.angleRad);
        float worldWheelX = tank.position.x + (wheel.localOffset.x * cosA - wheel.localOffset.y * sinA);
        float worldWheelY = tank.position.y + (wheel.localOffset.x * sinA + wheel.localOffset.y * cosA);

        float groundY = terrainHeightFn(worldWheelX);
        float distanceToGround = groundY - worldWheelY;

        if (distanceToGround < wheel.springRestLength) {
            wheel.isGrounded = true;
            groundedWheels++;
            float compression = wheel.springRestLength - distanceToGround;
            wheel.currentCompression = compression;

            // Hooke's Law with Viscous Damping: F = -k*x - c*v
            float springForce = wheel.stiffness * compression;
            float dampingForce = wheel.damping * tank.velocity.y;
            float netWheelForce = std::max(0.0f, springForce - dampingForce);

            totalSpringForceY -= netWheelForce;
            // Torque around Center of Mass: tau = r_x * F_y
            totalTorque += wheel.localOffset.x * (-netWheelForce * 0.08f);
        } else {
            wheel.isGrounded = false;
            wheel.currentCompression = 0.0f;
        }
    }

    tank.isGrounded = (groundedWheels > 0);
    // Apply suspension forces via RK4 in main loop
}

} // namespace TankPhysics
