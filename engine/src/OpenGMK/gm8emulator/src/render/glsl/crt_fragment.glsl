uniform sampler2D scene;
uniform vec2 resolution;
uniform float curvature;
uniform float scanline;
uniform float scanline_count;
uniform float mask;
uniform float aberration;
uniform float vignette;
uniform float blur;
uniform float noise;
uniform float brightness;
uniform float saturation;
uniform float glow;
uniform float corner;
uniform float gb_strength;
uniform float gb_dither;
uniform float gb_contrast;
uniform float gb_brightness;
uniform float gb_invert;
// x: filtro (0 sin filtro, 1 bilineal, 2 bilineal nítido, 3 Scale2x); y: rejilla; z: grises; w: sepia.
uniform vec4 fx;
uniform float gba;

in vec2 frag_uv;
out vec4 out_colour;

float noise_at(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

float bayer4(vec2 p) {
    vec2 q = mod(floor(p), 4.0);
    float value = 0.0;
    if (q.y < 1.0) {
        if (q.x < 1.0) value = 0.0;
        else if (q.x < 2.0) value = 8.0;
        else if (q.x < 3.0) value = 2.0;
        else value = 10.0;
    } else if (q.y < 2.0) {
        if (q.x < 1.0) value = 12.0;
        else if (q.x < 2.0) value = 4.0;
        else if (q.x < 3.0) value = 14.0;
        else value = 6.0;
    } else if (q.y < 3.0) {
        if (q.x < 1.0) value = 3.0;
        else if (q.x < 2.0) value = 11.0;
        else if (q.x < 3.0) value = 1.0;
        else value = 9.0;
    } else {
        if (q.x < 1.0) value = 15.0;
        else if (q.x < 2.0) value = 7.0;
        else if (q.x < 3.0) value = 13.0;
        else value = 5.0;
    }
    return value / 16.0;
}

vec3 gb_palette(float level) {
    if (level < 0.25) return vec3(0.10, 0.11, 0.08);
    if (level < 0.50) return vec3(0.32, 0.33, 0.24);
    if (level < 0.75) return vec3(0.65, 0.64, 0.50);
    return vec3(0.90, 0.88, 0.74);
}

vec3 fetch_px(ivec2 p, ivec2 size) {
    return texelFetch(scene, clamp(p, ivec2(0), size - ivec2(1)), 0).rgb;
}

vec3 bilinear_at(vec2 texel_pos, ivec2 size) {
    vec2 t = texel_pos - 0.5;
    ivec2 i = ivec2(floor(t));
    vec2 f = fract(t);
    vec3 a = mix(fetch_px(i, size), fetch_px(i + ivec2(1, 0), size), f.x);
    vec3 b = mix(fetch_px(i + ivec2(0, 1), size), fetch_px(i + ivec2(1, 1), size), f.x);
    return mix(a, b, f.y);
}

// Lee la escena aplicando el filtro de escalado. `px` son los píxeles del juego que caben en un
// píxel de la ventana (el derivado de la posición en texels): de ahí sale cuánto se amplía.
vec3 sample_src(vec2 uv, vec2 px) {
    int mode = int(fx.x + 0.5);
    if (mode == 0) {
        return texture(scene, uv).rgb;
    }
    ivec2 size = textureSize(scene, 0);
    vec2 texel_pos = uv * vec2(size);
    if (mode == 1) {
        return bilinear_at(texel_pos, size);
    }
    if (mode == 2) {
        // Bilineal nítido: el centro de cada píxel se queda plano y solo el borde se mezcla.
        vec2 up = max(1.0 / max(px, vec2(1e-4)), vec2(1.0));
        vec2 region = 0.5 - 0.5 / up;
        vec2 centre = fract(texel_pos) - 0.5;
        vec2 snapped = (centre - clamp(centre, -region, region)) * up + 0.5;
        return bilinear_at(floor(texel_pos) + snapped, size);
    }
    // Scale2x (EPX): cada píxel se parte en cuatro y un cuarto toma el color del vecino vertical
    // si este coincide con el vecino horizontal de su lado y ninguno coincide con el opuesto.
    ivec2 p = ivec2(floor(texel_pos));
    vec2 sub = fract(texel_pos);
    ivec2 dir = ivec2(sub.x < 0.5 ? -1 : 1, sub.y < 0.5 ? -1 : 1);
    vec3 centre_px = fetch_px(p, size);
    vec3 h = fetch_px(p + ivec2(dir.x, 0), size);
    vec3 v = fetch_px(p + ivec2(0, dir.y), size);
    vec3 h_opposite = fetch_px(p - ivec2(dir.x, 0), size);
    vec3 v_opposite = fetch_px(p - ivec2(0, dir.y), size);
    if (h == v && h != v_opposite && v != h_opposite) {
        return v;
    }
    return centre_px;
}

vec3 sample_rgb(vec2 uv, vec2 offset, vec2 px) {
    if (aberration == 0.0) {
        return sample_src(uv, px);
    }
    return vec3(
        sample_src(uv + offset, px).r,
        sample_src(uv, px).g,
        sample_src(uv - offset, px).b
    );
}

void main() {
    // The game framebuffer is bottom-up in GL, while the presented quad is top-down.
    vec2 uv = vec2(frag_uv.x, 1.0 - frag_uv.y);
    // Se calcula antes de cualquier salida anticipada: las derivadas piden flujo uniforme.
    vec2 px = fwidth(uv * vec2(textureSize(scene, 0)));
    vec2 centred = uv * 2.0 - 1.0;
    vec2 curved = centred * (1.0 + curvature * dot(centred, centred)) * 0.5 + 0.5;

    vec2 box = (curved - 0.5) * 2.0;
    vec2 inner = abs(box) - (1.0 - corner);
    float edge = length(max(inner, 0.0)) + min(max(inner.x, inner.y), 0.0) - corner;
    if (curved.x < 0.0 || curved.x > 1.0 || curved.y < 0.0 || curved.y > 1.0 || edge > 0.0) {
        out_colour = vec4(0.0, 0.0, 0.0, 1.0);
        return;
    }

    vec2 scene_size = vec2(textureSize(scene, 0));
    vec2 texel = 1.0 / scene_size;
    vec2 shift = (curved - 0.5) * aberration;
    vec3 colour = sample_rgb(curved, shift, px);

    if (blur > 0.0) {
        vec2 step_size = texel * blur;
        vec3 soft = sample_src(curved + vec2(step_size.x, 0.0), px);
        soft += sample_src(curved - vec2(step_size.x, 0.0), px);
        soft += sample_src(curved + vec2(0.0, step_size.y), px);
        soft += sample_src(curved - vec2(0.0, step_size.y), px);
        colour = mix(colour, soft * 0.25, clamp(blur, 0.0, 1.0) * 0.35);
    }

    float scan = 0.5 + 0.5 * sin(uv.y * scanline_count * 3.14159265);
    colour *= 1.0 - scanline * scan;

    float grille = mod(gl_FragCoord.x, 3.0);
    vec3 aperture = vec3(1.0);
    if (grille < 1.0) {
        aperture = vec3(1.0, 0.38, 0.38);
    } else if (grille < 2.0) {
        aperture = vec3(0.38, 1.0, 0.38);
    } else {
        aperture = vec3(0.38, 0.38, 1.0);
    }
    colour *= mix(vec3(1.0), aperture, clamp(mask, 0.0, 1.0));

    float vig = smoothstep(0.95, 0.25, length(centred));
    colour *= mix(1.0, vig, clamp(vignette, 0.0, 1.0));

    float luminance = dot(colour, vec3(0.299, 0.587, 0.114));
    colour = mix(vec3(luminance), colour, saturation);
    colour *= brightness;

    if (glow > 0.0) {
        vec2 bloom_step = texel * 1.5;
        vec3 bloom = sample_src(curved + vec2(bloom_step.x, 0.0), px);
        bloom += sample_src(curved - vec2(bloom_step.x, 0.0), px);
        bloom += sample_src(curved + vec2(0.0, bloom_step.y), px);
        bloom += sample_src(curved - vec2(0.0, bloom_step.y), px);
        bloom *= 0.25;
        bloom = max(bloom - 0.45, 0.0) * 1.7;
        colour += bloom * glow;
    }

    // Rejilla LCD: oscurece el borde de cada píxel del juego.
    if (fx.y > 0.0) {
        vec2 f = fract(curved * vec2(textureSize(scene, 0)));
        vec2 d = min(f, 1.0 - f);
        float line = 1.0 - smoothstep(0.0, 0.22, min(d.x, d.y));
        colour *= 1.0 - clamp(fx.y, 0.0, 1.0) * line;
    }

    float grey = dot(colour, vec3(0.299, 0.587, 0.114));
    colour = mix(colour, vec3(grey), clamp(fx.z, 0.0, 1.0));
    if (fx.w > 0.0) {
        vec3 tinted = vec3(
            dot(colour, vec3(0.393, 0.769, 0.189)),
            dot(colour, vec3(0.349, 0.686, 0.168)),
            dot(colour, vec3(0.272, 0.534, 0.131))
        );
        colour = mix(colour, min(tinted, vec3(1.0)), clamp(fx.w, 0.0, 1.0));
    }
    if (gba > 0.0) {
        // Pantalla de la GBA: gamma alto, canales algo mezclados y menos brillo.
        vec3 lcd = pow(max(colour, 0.0), vec3(3.2));
        vec3 corrected = vec3(
            0.84 * lcd.r + 0.14 * lcd.g + 0.02 * lcd.b,
            0.10 * lcd.r + 0.76 * lcd.g + 0.14 * lcd.b,
            0.04 * lcd.r + 0.16 * lcd.g + 0.80 * lcd.b
        );
        corrected = pow(max(corrected, 0.0), vec3(1.0 / 2.2)) * 1.18;
        colour = mix(colour, corrected, clamp(gba, 0.0, 1.0));
    }

    float grain = noise_at(gl_FragCoord.xy + resolution);
    colour += (grain - 0.5) * noise;

    if (gb_strength > 0.0) {
        float level = dot(colour, vec3(0.299, 0.587, 0.114));
        level = clamp((level - 0.5) * gb_contrast + 0.5, 0.0, 1.0);
        level = clamp(level * gb_brightness, 0.0, 1.0);
        vec2 source_pixel = floor(curved * scene_size);
        float dither_band = 4.0 * level * (1.0 - level);
        level += (bayer4(source_pixel) - 0.5) * gb_dither * dither_band * 0.30;
        level = clamp(level, 0.0, 0.999);
        if (gb_invert > 0.5) level = 1.0 - level;
        vec3 mapped = gb_palette(level);
        colour = mix(colour, mapped, clamp(gb_strength, 0.0, 1.0));
    }

    out_colour = vec4(clamp(colour, 0.0, 1.0), 1.0);
}
