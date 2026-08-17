#pragma once

#include <cmath>
#include <vector>
#include <string>
#include <algorithm>
#include <memory>

/**
 * ============================================================================
 * TANK CRAFT - HIGH PERFORMANCE NATIVE C++ PHYSICS & BALLISTICS ENGINE (C++20)
 * ============================================================================
 * High-precision RK4 numerical integration, Rigid Body Multi-wheel Suspension,
 * Continuous Collision Detection (CCD), and Krupp/De Marre Sloped Armor Penetration.
 * Compatible with Android NDK, Desktop PC (Windows/Linux/macOS), and WebAssembly.
 */

namespace TankPhysics {

constexpr float GRAVITY = 980.0f;              // px/s^2
constexpr float AIR_DRAG_COEFFICIENT = 0.0018f; // Aerodynamic drag
constexpr float GROUND_FRICTION = 0.88f;
constexpr float PI = 3.14159265358979323846f;
constexpr float DEG_TO_RAD = PI / 180.0f;
constexpr float RAD_TO_DEG = 180.0f / PI;

struct Vec2 {
    float x{0.0f};
    float y{0.0f};

    constexpr Vec2() = default;
    constexpr Vec2(float _x, float _y) : x(_x), y(_y) {}

    Vec2 operator+(const Vec2& o) const { return Vec2(x + o.x, y + o.y); }
    Vec2 operator-(const Vec2& o) const { return Vec2(x - o.x, y - o.y); }
    Vec2 operator*(float s) const { return Vec2(x * s, y * s); }
    Vec2 operator/(float s) const { return Vec2(x / s, y / s); }
    Vec2& operator+=(const Vec2& o) { x += o.x; y += o.y; return *this; }

    float lengthSq() const { return x * x + y * y; }
    float length() const { return std::sqrt(lengthSq()); }
    float dot(const Vec2& o) const { return x * o.x + y * o.y; }

    Vec2 normalized() const {
        float l = length();
        return l > 1e-6f ? Vec2(x / l, y / l) : Vec2(0.0f, 0.0f);
    }
};

enum class HitResultType {
    PENETRATED,
    RICOCHET,
    NON_PENETRATION,
    OVERMATCH_CRUSH,
    SPALL_FRAGMENT
};

struct BallisticReport {
    HitResultType type;
    float impactAngleDeg;
    float nominalArmorMm;
    float effectiveArmorMm;
    float damageDealt;
    float spallDamage;
};

struct WheelContact {
    Vec2 localOffset;
    float springLength;
    float springRestLength;
    float stiffness;
    float damping;
    float currentCompression;
    bool isGrounded;
};

struct RigidBodyState {
    Vec2 position;
    Vec2 velocity;
    float angleRad{0.0f};
    float angularVelocity{0.0f};
    float massKg{15000.0f};
    float momentOfInertia{25000.0f};
    bool isGrounded{false};
};

struct ProjectileState {
    int64_t id{0};
    Vec2 position;
    Vec2 velocity;
    float massKg{8.5f};
    float caliberMm{120.0f};
    float penetrationMm{350.0f};
    float damage{280.0f};
    float lifetimeSec{4.0f};
    bool isDestroyed{false};
};

class NativePhysicsSolver {
public:
    NativePhysicsSolver() = default;

    // 4th Order Runge-Kutta (RK4) Integrator for Vehicle Position & Velocity
    static RigidBodyState integrateRK4(
        const RigidBodyState& current,
        const Vec2& netForce,
        float netTorque,
        float dt
    );

    // Continuous Collision Detection (CCD) Raycast
    static bool raycastContinuous(
        const Vec2& start,
        const Vec2& end,
        const Vec2& boxMin,
        const Vec2& boxMax,
        Vec2& outHitPoint,
        Vec2& outHitNormal
    );

    // Armor Penetration & Sloped Angle Calculations
    static BallisticReport evaluatePenetration(
        const ProjectileState& projectile,
        float targetArmorThicknessMm,
        float targetArmorAngleDeg,
        const Vec2& hitNormal
    );

    // Multi-wheel Suspension Solver
    static void solveSuspension(
        RigidBodyState& tank,
        std::vector<WheelContact>& wheels,
        float (*terrainHeightFn)(float x),
        float dt
    );
};

} // namespace TankPhysics
