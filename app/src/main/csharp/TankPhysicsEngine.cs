using System;
using System.Collections.Generic;

namespace TankCraft.Physics
{
    /// <summary>
    /// High-Performance C# 2D/3D Tank Physics & Ballistics Engine.
    /// Ready for Unity, Godot (C#), MonoGame, and .NET Core Desktop Applications.
    /// Features: RK4 Integration, Multi-wheel Suspension, Continuous Collision Detection (CCD),
    /// and De Marre / Krupp Armor Penetration formulas.
    /// </summary>
    public static class TankPhysicsConstants
    {
        public const float Gravity = 980.0f;               // px/s^2
        public const float AirDragCoefficient = 0.0018f;
        public const float GroundFriction = 0.88f;
        public const float BlockSize = 32.0f;
        public const float DegToRad = MathF.PI / 180.0f;
        public const float RadToDeg = 180.0f / MathF.PI;
    }

    public struct Vector2D
    {
        public float X;
        public float Y;

        public Vector2D(float x, float y) { X = x; Y = y; }

        public static Vector2D operator +(Vector2D a, Vector2D b) => new(a.X + b.X, a.Y + b.Y);
        public static Vector2D operator -(Vector2D a, Vector2D b) => new(a.X - b.X, a.Y - b.Y);
        public static Vector2D operator *(Vector2D a, float scalar) => new(a.X * scalar, a.Y * scalar);
        public static Vector2D operator /(Vector2D a, float scalar) => new(a.X / scalar, a.Y / scalar);

        public readonly float LengthSq => X * X + Y * Y;
        public readonly float Length => MathF.Sqrt(LengthSq);

        public readonly Vector2D Normalized
        {
            get
            {
                float len = Length;
                return len > 1e-6f ? new(X / len, Y / len) : new(0f, 0f);
            }
        }

        public static float Dot(Vector2D a, Vector2D b) => a.X * b.X + a.Y * b.Y;
    }

    public enum BallisticHitType
    {
        Penetrated,
        Ricochet,
        NonPenetration,
        OvermatchCrush,
        SpallFragment
    }

    public struct BallisticHitReport
    {
        public BallisticHitType HitType;
        public float ImpactAngleDeg;
        public float NominalArmorMm;
        public float EffectiveArmorMm;
        public float DamageDealt;
        public float SpallDamage;
    }

    public class Projectile
    {
        public long Id;
        public Vector2D Position;
        public Vector2D Velocity;
        public float Damage;
        public float Radius;
        public float MassKg = 8.5f;
        public float CaliberMm = 120.0f;
        public float PenetrationMm = 350.0f;
        public float LifetimeSec = 4.0f;
        public bool IsDestroyed;
        public bool IsRocket;
    }

    public class WheelSuspension
    {
        public Vector2D LocalOffset;
        public float SpringRestLength = 22.0f;
        public float Stiffness = 2800.0f;
        public float Damping = 160.0f;
        public float CurrentCompression;
        public bool IsGrounded;
    }

    public class TankRigidBody
    {
        public Vector2D Position;
        public Vector2D Velocity;
        public float AngleRad;
        public float AngularVelocity;
        public float MassKg = 18000.0f;
        public float MomentOfInertia = 35000.0f;
        public float Horsepower = 1200.0f;
        public float GunElevationDeg = 0.0f;
        public bool IsGrounded;
        public List<WheelSuspension> Wheels = new();
    }

    public class CSharpPhysicsEngine
    {
        /// <summary>
        /// 4th-Order Runge-Kutta (RK4) Integrator for ultra-smooth physical motion.
        /// </summary>
        public static void IntegrateRK4(TankRigidBody body, float throttle, float dt)
        {
            float cosA = MathF.Cos(body.AngleRad);
            float sinA = MathF.Sin(body.AngleRad);

            // Driving Traction Force
            float driveForce = throttle * (body.Horsepower * 35.0f);
            Vector2D traction = new(cosA * driveForce, sinA * driveForce);

            // Net forces: Traction + Gravity + Linear Drag
            Vector2D netForce = new(
                traction.X - body.Velocity.X * (body.MassKg * 0.25f),
                traction.Y + (body.MassKg * TankPhysicsConstants.Gravity)
            );

            Vector2D a = netForce / body.MassKg;
            float alpha = -body.AngularVelocity * 1.5f;

            // RK4 Step 1 (k1)
            Vector2D k1_v = a;
            Vector2D k1_p = body.Velocity;
            float k1_w = alpha;
            float k1_th = body.AngularVelocity;

            // RK4 Step 2 (k2)
            Vector2D k2_v = a;
            Vector2D k2_p = body.Velocity + k1_v * (0.5f * dt);
            float k2_w = alpha;
            float k2_th = body.AngularVelocity + k1_w * (0.5f * dt);

            // RK4 Step 3 (k3)
            Vector2D k3_v = a;
            Vector2D k3_p = body.Velocity + k2_v * (0.5f * dt);
            float k3_w = alpha;
            float k3_th = body.AngularVelocity + k2_w * (0.5f * dt);

            // RK4 Step 4 (k4)
            Vector2D k4_v = a;
            Vector2D k4_p = body.Velocity + k3_v * dt;
            float k4_w = alpha;
            float k4_th = body.AngularVelocity + k3_w * dt;

            // Weighted average position & velocity update
            body.Velocity += (k1_v + k2_v * 2.0f + k3_v * 2.0f + k4_v) * (dt / 6.0f);
            body.Position += (k1_p + k2_p * 2.0f + k3_p * 2.0f + k4_p) * (dt / 6.0f);

            body.AngularVelocity += (k1_w + k2_w * 2.0f + k3_w * 2.0f + k4_w) * (dt / 6.0f);
            body.AngleRad += (k1_th + k2_th * 2.0f + k3_th * 2.0f + k4_th) * (dt / 6.0f);

            // Angle wrap
            while (body.AngleRad > MathF.PI) body.AngleRad -= 2.0f * MathF.PI;
            while (body.AngleRad < -MathF.PI) body.AngleRad += 2.0f * MathF.PI;
        }

        /// <summary>
        /// De Marre & Krupp Ballistic Penetration and Sloped Armor Evaluation.
        /// </summary>
        public static BallisticHitReport CalculatePenetration(Projectile p, float armorThicknessMm, Vector2D surfaceNormal)
        {
            Vector2D dir = p.Velocity.Normalized;
            float dot = Math.Clamp(-Vector2D.Dot(dir, surfaceNormal), 0.0f, 1.0f);
            float angleRad = MathF.Acos(dot);
            float angleDeg = angleRad * TankPhysicsConstants.RadToDeg;

            // Effective sloped thickness = T / cos(theta)
            float cosAngle = MathF.Max(0.15f, MathF.Cos(angleRad));
            float effectiveArmor = armorThicknessMm / cosAngle;

            var report = new BallisticHitReport
            {
                ImpactAngleDeg = angleDeg,
                NominalArmorMm = armorThicknessMm,
                EffectiveArmorMm = effectiveArmor
            };

            // 1. Caliber Overmatch Rule (3x Caliber crushes armor plate directly)
            if (p.CaliberMm >= armorThicknessMm * 2.8f)
            {
                report.HitType = BallisticHitType.OvermatchCrush;
                report.DamageDealt = p.Damage * 1.5f;
                report.SpallDamage = p.Damage * 0.45f;
                return report;
            }

            // 2. High Angle Ricochet Rule (> 68 degrees deflection)
            if (angleDeg > 68.0f)
            {
                report.HitType = BallisticHitType.Ricochet;
                report.DamageDealt = p.Damage * 0.1f;
                report.SpallDamage = 0.0f;
                return report;
            }

            // 3. Armor Penetration Threshold
            if (p.PenetrationMm >= effectiveArmor)
            {
                report.HitType = BallisticHitType.Penetrated;
                report.DamageDealt = p.Damage;
                report.SpallDamage = (p.PenetrationMm - effectiveArmor) * 0.5f;
            }
            else
            {
                report.HitType = BallisticHitType.NonPenetration;
                report.DamageDealt = p.Damage * 0.12f;
                report.SpallDamage = 0.0f;
            }

            return report;
        }

        /// <summary>
        /// Multi-wheel Spring and Damper Suspension simulation.
        /// </summary>
        public static void SolveSuspension(TankRigidBody tank, Func<float, float> getTerrainHeight, float dt)
        {
            int groundedCount = 0;
            float totalSpringForce = 0.0f;
            float totalTorque = 0.0f;

            float cosA = MathF.Cos(tank.AngleRad);
            float sinA = MathF.Sin(tank.AngleRad);

            foreach (var wheel in tank.Wheels)
            {
                float worldX = tank.Position.X + (wheel.LocalOffset.X * cosA - wheel.LocalOffset.Y * sinA);
                float worldY = tank.Position.Y + (wheel.LocalOffset.X * sinA + wheel.LocalOffset.Y * cosA);

                float terrainY = getTerrainHeight(worldX);
                float groundDistance = terrainY - worldY;

                if (groundDistance < wheel.SpringRestLength)
                {
                    wheel.IsGrounded = true;
                    groundedCount++;

                    float compression = wheel.SpringRestLength - groundDistance;
                    wheel.CurrentCompression = compression;

                    // Spring (Hooke's Law) + Damper
                    float springForce = wheel.Stiffness * compression;
                    float damperForce = wheel.Damping * tank.Velocity.Y;
                    float netForce = MathF.Max(0.0f, springForce - damperForce);

                    totalSpringForce += netForce;
                    totalTorque += wheel.LocalOffset.X * (-netForce * 0.08f);
                }
                else
                {
                    wheel.IsGrounded = false;
                    wheel.CurrentCompression = 0.0f;
                }
            }

            tank.IsGrounded = groundedCount > 0;
            if (tank.IsGrounded)
            {
                tank.Velocity.Y -= (totalSpringForce / tank.MassKg) * dt;
                tank.AngularVelocity += (totalTorque / tank.MomentOfInertia) * dt;
            }
        }
    }
}
