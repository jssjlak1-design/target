package dev.example.targetesp.target;

import org.joml.Vector3f;

/** Один переиспользуемый снимок состояния цели на кадр. Всё в координатах относительно камеры. */
public final class TargetFrame {
    public final Vector3f center = new Vector3f();   // центр тела, camera-relative
    public final Vector3f vel = new Vector3f();     // сглаженная скорость, блоков/с
    public final Vector3f right = new Vector3f(), up = new Vector3f(), forward = new Vector3f(); // базис камеры (forward — от камеры в сцену)
    public final Vector3f toCam = new Vector3f();   // единичный вектор от цели к камере
    public float alpha, hit, hitVel, flash, sinceHit, time, dt, radius, height, camDist;
    public boolean hitPulse;                         // true ровно один кадр после удара
    public Palette palette;
}
