layout(std140) uniform Frame {
    mat4 uProj;
    mat4 uView;
    vec4 uColorA;    // основной
    vec4 uColorB;    // акцентный
    vec4 uColorHit;  // вспышка
    vec4 uP0;        // x=time, y=alpha(fade), z=hit(spring), w=flash(hurtTime)
    vec4 uP1;        // эффект-специфичные
    vec4 uP2;
};
