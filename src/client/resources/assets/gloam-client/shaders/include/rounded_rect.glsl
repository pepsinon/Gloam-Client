layout(location = 0) in vec4 vertexColor;
layout(location = 1) in vec2 localPos;
layout(location = 2) flat in vec2 halfSize;
layout(location = 3) flat in vec4 radii;
layout(location = 4) flat in float edgeWidth;

float roundedBoxDistance(vec2 point, vec2 extent, float radius) {
    vec2 offset = abs(point) - extent + radius;
    return length(max(offset, 0.0)) + min(max(offset.x, offset.y), 0.0) - radius;
}

float roundedRectDistance() {
    float radius = localPos.x < 0.0
        ? (localPos.y < 0.0 ? radii.x : radii.w)
        : (localPos.y < 0.0 ? radii.y : radii.z);
    radius = min(radius, min(halfSize.x, halfSize.y));
    return roundedBoxDistance(localPos, halfSize, radius);
}

float roundedRectCoverage() {
    float distance = roundedRectDistance();
    float antialias = max(fwidth(distance), 1e-4);
    return clamp(0.5 - distance / antialias, 0.0, 1.0);
}
