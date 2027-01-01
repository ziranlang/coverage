package maths;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.math.collision.*;
import com.badlogic.gdx.utils.*;

/** Compares the vectors, matrices, shapes and curves bit for bit, with random values. */
public class Main {
  static RandomXS128 r = new RandomXS128(42, 77);
  static float value() { return (r.nextFloat() - 0.5f) * 20; }
  static StringBuilder b = new StringBuilder();
  static void add(float v) { b.append(' ').append(Float.floatToIntBits(v)); }
  static void add(Vector2 v) {
    add(v.x);
    add(v.y);
  }
  static void add(Vector3 v) {
    add(v.x);
    add(v.y);
    add(v.z);
  }
  static void add(Vector4 v) {
    add(v.x);
    add(v.y);
    add(v.z);
    add(v.w);
  }
  static void add(Quaternion v) {
    add(v.x);
    add(v.y);
    add(v.z);
    add(v.w);
  }
  static void add(float[] v) {
    for (float x : v) add(x);
  }
  static void group(String s) {
    System.out.println(b);
    b.setLength(0);
    b.append(s);
  }
  static Vector2 v2() { return new Vector2(value(), value()); }
  static Vector3 v3() { return new Vector3(value(), value(), value()); }
  static Vector4 v4() { return new Vector4(value(), value(), value(), value()); }
  static Quaternion q() { return new Quaternion(value(), value(), value(), value()).nor(); }
  static Matrix3 m3() {
    return new Matrix3(
        new float[] {value(), value(), value(), value(), value(), value(), value(), value(), value()});
  }
  static Matrix4 m4() {
    float[] v = new float[16];
    for (int i = 0; i < 16; i++) v[i] = value();
    return new Matrix4(v);
  }
  static Affine2 af() {
    Affine2 t = new Affine2();
    t.m00 = value();
    t.m01 = value();
    t.m02 = value();
    t.m10 = value();
    t.m11 = value();
    t.m12 = value();
    return t;
  }
  static void add(Affine2 t) {
    add(t.m00);
    add(t.m01);
    add(t.m02);
    add(t.m10);
    add(t.m11);
    add(t.m12);
  }
  static final int N = 12;
  static void two() {
    group("v2.len");
    for (int i = 0; i < N; i++) {
      Vector2 v = v2();
      add(v.len());
      add(v.len2());
      add(Vector2.len(v.x, v.y));
      add(Vector2.len2(v.x, v.y));
    }
    group("v2.nor");
    for (int i = 0; i < N; i++) add(v2().nor());
    group("v2.dot");
    for (int i = 0; i < N; i++) {
      Vector2 v = v2(), w = v2();
      add(v.dot(w));
      add(v.crs(w));
      add(v.dst(w));
      add(v.dst2(w));
      add(v.dst(w.x, w.y));
      add(v.crs(w.x, w.y));
      add(v.dot(w.x, w.y));
      add(Vector2.dst(v.x, v.y, w.x, w.y));
      add(Vector2.dot(v.x, v.y, w.x, w.y));
    }
    group("v2.arith");
    for (int i = 0; i < N; i++) {
      Vector2 w = v2();
      add(v2().add(w));
      add(v2().sub(w));
      add(v2().scl(w));
      add(v2().scl(value()));
      add(v2().mulAdd(w, value()));
      add(v2().mulAdd(w, v2()));
      add(v2().lerp(w, r.nextFloat()));
      add(v2().interpolate(w, r.nextFloat(), Interpolation.sine));
    }
    group("v2.limit");
    for (int i = 0; i < N; i++) {
      add(v2().limit(3.3f));
      add(v2().limit2(7.1f));
      add(v2().clamp(4f, 5.5f));
      add(v2().setLength(value()));
      add(v2().setLength2(Math.abs(value())));
    }
    group("v2.angle");
    for (int i = 0; i < N; i++) {
      Vector2 w = v2();
      add(v2().angleDeg());
      add(v2().angleRad());
      add(v2().angleDeg(w));
      add(v2().angleRad(w));
      add(v2().angle(w));
      add(Vector2.angleDeg(w.x, w.y));
      add(Vector2.angleRad(w.x, w.y));
    }
    group("v2.rotate");
    for (int i = 0; i < N; i++) {
      Vector2 w = v2();
      add(v2().rotateDeg(value() * 20));
      add(v2().rotateRad(value()));
      add(v2().rotateAroundDeg(w, value() * 20));
      add(v2().rotateAroundRad(w, value()));
      add(v2().setAngleDeg(value()));
      add(v2().setAngleRad(value()));
      add(v2().rotate90(1));
    }
    group("v2.mul");
    for (int i = 0; i < N; i++) add(v2().mul(m3()));
  }
  static void three() {
    group("v3.len");
    for (int i = 0; i < N; i++) {
      Vector3 v = v3();
      add(v.len());
      add(v.len2());
      add(Vector3.len(v.x, v.y, v.z));
      add(Vector3.len2(v.x, v.y, v.z));
    }
    group("v3.nor");
    for (int i = 0; i < N; i++) add(v3().nor());
    group("v3.dot");
    for (int i = 0; i < N; i++) {
      Vector3 v = v3(), w = v3();
      add(v.dot(w));
      add(v.dst(w));
      add(v.dst2(w));
      add(v.dst(w.x, w.y, w.z));
      add(Vector3.dst(v.x, v.y, v.z, w.x, w.y, w.z));
      add(Vector3.dot(v.x, v.y, v.z, w.x, w.y, w.z));
      add(new Vector3(v).crs(w));
      add(new Vector3(v).crs(w.x, w.y, w.z));
    }
    group("v3.arith");
    for (int i = 0; i < N; i++) {
      Vector3 w = v3();
      add(v3().add(w));
      add(v3().sub(w));
      add(v3().scl(w));
      add(v3().scl(value()));
      add(v3().mulAdd(w, value()));
      add(v3().mulAdd(w, v3()));
      add(v3().lerp(w, r.nextFloat()));
      add(v3().interpolate(w, r.nextFloat(), Interpolation.sine));
    }
    group("v3.slerp");
    for (int i = 0; i < N; i++) {
      Vector3 w = v3().nor();
      add(v3().nor().slerp(w, r.nextFloat()));
    }
    group("v3.limit");
    for (int i = 0; i < N; i++) {
      add(v3().limit(3.3f));
      add(v3().limit2(7.1f));
      add(v3().clamp(4f, 5.5f));
      add(v3().setLength(value()));
      add(v3().setLength2(Math.abs(value())));
    }
    group("v3.rotate");
    for (int i = 0; i < N; i++) {
      Vector3 w = v3();
      add(v3().rotate(w, value() * 20));
      add(v3().rotateRad(w, value()));
      add(v3().rotate(value() * 20, w.x, w.y, w.z));
    }
    group("v3.mul");
    for (int i = 0; i < N; i++) {
      add(v3().mul(m3()));
      add(v3().mul(m4()));
      add(v3().mul(q()));
      add(v3().traMul(m3()));
      add(v3().traMul(m4()));
      add(v3().rot(m4()));
      add(v3().unrotate(m4()));
      add(v3().untransform(m4()));
      add(v3().prj(m4()));
    }
    group("v3.sphere");
    for (int i = 0; i < N; i++) {
      add(new Vector3().setFromSpherical(value(), value()));
    }
    group("v4.len");
    for (int i = 0; i < N; i++) {
      Vector4 v = v4(), w = v4();
      add(v.len());
      add(v.len2());
      add(v.dot(w));
      add(v.dst(w));
      add(v.dst2(w));
      add(new Vector4(v).nor());
    }
    group("v4.arith");
    for (int i = 0; i < N; i++) {
      Vector4 w = v4();
      add(v4().add(w));
      add(v4().sub(w));
      add(v4().scl(w));
      add(v4().scl(value()));
      add(v4().mulAdd(w, value()));
      add(v4().lerp(w, r.nextFloat()));
      add(v4().limit(3));
      add(v4().clamp(4, 5));
      add(v4().setLength(3.7f));
    }
  }
  static void rest() {
    group("q.mul");
    for (int i = 0; i < N; i++) {
      Quaternion p = q(), o = q();
      add(new Quaternion(p).mul(o));
      add(new Quaternion(p).mulLeft(o));
      add(p.dot(o));
      add(p.len());
      add(p.len2());
      add(new Quaternion(p).add(o));
      add(new Quaternion(p).mul(value()));
      add(new Quaternion(p).transform(v3()));
    }
    group("q.nor");
    for (int i = 0; i < N; i++) {
      add(new Quaternion(value(), value(), value(), value()).nor());
    }
    group("q.axis");
    for (int i = 0; i < N; i++) {
      Vector3 w = v3();
      add(new Quaternion().setFromAxis(w, value() * 20));
      add(new Quaternion().setFromAxisRad(w, value()));
      add(new Quaternion().setEulerAngles(value(), value(), value()));
      add(new Quaternion().setEulerAnglesRad(value(), value(), value()));
      add(new Quaternion().setFromCross(v3().nor(), v3().nor()));
    }
    group("q.euler");
    for (int i = 0; i < N; i++) {
      Quaternion p = q();
      add(p.getPitch());
      add(p.getYaw());
      add(p.getRoll());
      add(p.getPitchRad());
      add(p.getAngle());
      add(p.getAngleRad());
      Vector3 x = new Vector3();
      add(p.getAxisAngle(x));
      add(x);
      add(p.getAngleAround(v3()));
    }
    group("q.slerp");
    for (int i = 0; i < N; i++) {
      Quaternion o = q();
      add(q().slerp(o, r.nextFloat()));
      add(q().exp(r.nextFloat()));
    }
    group("q.matrix");
    for (int i = 0; i < N; i++) {
      float[] v = new float[16];
      q().toMatrix(v);
      add(v);
      add(new Quaternion().setFromMatrix(new Matrix4(q())));
      add(new Quaternion().setFromMatrix(true, m4()));
    }
    group("m3.mul");
    for (int i = 0; i < N; i++) {
      add(m3().mul(m3()).val);
      add(m3().mulLeft(m3()).val);
      add(m3().det());
      add(m3().inv().val);
    }
    group("m3.ops");
    for (int i = 0; i < N; i++) {
      add(m3().translate(value(), value()).val);
      add(m3().scale(value(), value()).val);
      add(m3().rotate(value()).val);
      add(m3().trn(value(), value()).val);
      add(m3().getRotation());
      add(m3().getRotationRad());
      add(m3().getScale(new Vector2()));
      add(new Matrix3().setToRotation(value() * 20).val);
      add(new Matrix3().setToRotation(v3().nor(), value()).val);
    }
    group("m4.mul");
    for (int i = 0; i < N; i++) {
      add(m4().mul(m4()).val);
      add(m4().mulLeft(m4()).val);
      add(m4().det());
      add(m4().det3x3());
      add(m4().inv().val);
    }
    group("m4.ops");
    for (int i = 0; i < N; i++) {
      add(m4().translate(value(), value(), value()).val);
      add(m4().scale(value(), value(), value()).val);
      add(m4().rotate(v3(), value() * 20).val);
      add(m4().rotateRad(v3(), value()).val);
      add(m4().rotate(q()).val);
      add(m4().rotate(v3().nor(), v3().nor()).val);
      add(m4().getScaleX());
      add(m4().getScale(new Vector3()));
      add(m4().getRotation(new Quaternion(), true));
    }
    group("m4.set");
    for (int i = 0; i < N; i++) {
      add(new Matrix4().setToRotation(v3(), value() * 20).val);
      add(new Matrix4().setToLookAt(v3(), v3()).val);
      add(new Matrix4().setToLookAt(v3(), v3(), v3()).val);
      add(new Matrix4().setToProjection(0.1f, 100, 67 + value(), 1.3f).val);
      add(new Matrix4().setToOrtho(value(), value(), value(), value(), value(), value()).val);
      add(new Matrix4().setFromEulerAngles(value(), value(), value()).val);
      add(new Matrix4(v3(), q(), v3()).val);
      add(m4().lerp(m4(), 0.3f).val);
      add(new Matrix4(q()).avg(new Matrix4(q()), 0.4f).val);
      add(new Matrix4().setToWorld(v3(), v3(), v3()).val);
    }
    group("aff.mul");
    for (int i = 0; i < N; i++) {
      add(af().mul(af()));
      add(af().preMul(af()));
      add(af().det());
      add(af().inv());
      Vector2 w = v2();
      af().applyTo(w);
      add(w);
    }
    group("aff.ops");
    for (int i = 0; i < N; i++) {
      add(af().translate(value(), value()));
      add(af().scale(value(), value()));
      add(af().rotate(value() * 20));
      add(af().rotateRad(value()));
      add(af().shear(value(), value()));
      add(af().preTranslate(value(), value()));
      add(af().preScale(value(), value()));
      add(af().preRotate(value() * 20));
      add(af().preShear(value(), value()));
      add(new Affine2().setToTrnRotScl(value(), value(), value() * 20, value(), value()));
      add(new Affine2().setToTrnRotRadScl(value(), value(), value(), value(), value()));
      add(new Affine2().setToProduct(af(), af()));
    }
  }
  static void shapes(String[] none) {
    group("rect");
    for (int i = 0; i < N; i++) {
      Rectangle k = new Rectangle(value(), value(), Math.abs(value()), Math.abs(value())),
                o = new Rectangle(value(), value(), Math.abs(value()), Math.abs(value()));
      add(k.area());
      add(k.perimeter());
      add(k.getAspectRatio());
      add(k.getCenter(new Vector2()));
      k.merge(o);
      add(k.x);
      add(k.width);
      k.fitInside(o);
      add(k.x);
      add(k.width);
      k.fitOutside(o);
      add(k.x);
      add(k.height);
    }
    group("circle");
    for (int i = 0; i < N; i++) {
      Circle c = new Circle(value(), value(), Math.abs(value()));
      add(c.area());
      add(c.circumference());
      Ellipse e = new Ellipse(value(), value(), Math.abs(value()), Math.abs(value()));
      add(e.area());
      add(e.circumference());
      add(new Circle(v2(), v2()).radius);
      add(c.contains(value(), value()) ? 1 : 0);
      add(e.contains(value(), value()) ? 1 : 0);
    }
    group("polygon");
    for (int i = 0; i < N; i++) {
      Polygon p =
          new Polygon(new float[] {value(), value(), value(), value(), value(), value(), value(), value()});
      p.setOrigin(value(), value());
      p.setPosition(value(), value());
      p.rotate(value() * 20);
      p.scale(value());
      add(p.getTransformedVertices());
      add(p.area());
      add(p.getCentroid(new Vector2()));
      add(p.getBoundingRectangle().width);
      Polyline l = new Polyline(new float[] {value(), value(), value(), value(), value(), value()});
      l.setRotation(value());
      add(l.getLength());
      add(l.getScaledLength());
      add(l.getTransformedVertices());
    }
    group("geoutils");
    for (int i = 0; i < N; i++) {
      float[] p = {value(), value(), value(), value(), value(), value(), value(), value()};
      add(GeometryUtils.polygonArea(p, 0, 8));
      add(GeometryUtils.polygonCentroid(p, 0, 8, new Vector2()));
      add(GeometryUtils.triangleArea(value(), value(), value(), value(), value(), value()));
      add(GeometryUtils.triangleCentroid(
          value(), value(), value(), value(), value(), value(), new Vector2()));
      add(GeometryUtils.triangleCircumcenter(
          value(), value(), value(), value(), value(), value(), new Vector2()));
      add(GeometryUtils.triangleCircumradius(value(), value(), value(), value(), value(), value()));
      add(GeometryUtils.triangleQuality(value(), value(), value(), value(), value(), value()));
      add(GeometryUtils.quadrilateralCentroid(
          value(), value(), value(), value(), value(), value(), value(), value(), new Vector2()));
      add(GeometryUtils.toBarycoord(v2(), v2(), v2(), v2(), new Vector2()));
      add(GeometryUtils.fromBarycoord(v2(), v2(), v2(), v2(), new Vector2()));
      add(GeometryUtils.lowestPositiveRoot(value(), value(), value()));
    }
    group("intersect2");
    for (int i = 0; i < N; i++) {
      add(Intersector.distanceLinePoint(value(), value(), value(), value(), value(), value()));
      add(Intersector.distanceSegmentPoint(value(), value(), value(), value(), value(), value()));
      add(Intersector.nearestSegmentPoint(v2(), v2(), v2(), new Vector2()));
      Vector2 x = new Vector2();
      Intersector.intersectLines(value(), value(), value(), value(), value(), value(), value(), value(), x);
      add(x);
      x.setZero();
      Intersector.intersectSegments(
          value(), value(), value(), value(), value(), value(), value(), value(), x);
      add(x);
      add(Intersector.intersectRayRay(v2(), v2(), v2(), v2()));
      Intersector.MinimumTranslationVector t = new Intersector.MinimumTranslationVector();
      if (Intersector.overlapConvexPolygons(
              new float[] {value(), value(), value(), value(), value(), value()},
              new float[] {value(), value(), value(), value(), value(), value()}, t)) {
        add(t.normal);
        add(t.depth);
      }
    }
    group("intersect3");
    for (int i = 0; i < N * 4; i++) {
      Vector3 x = new Vector3();
      Ray y = new Ray(v3(), v3().nor());
      Plane p = new Plane(v3().nor(), value());
      if (Intersector.intersectRayPlane(y, p, x)) add(x);
      if (Intersector.intersectRaySphere(y, v3(), 8, x)) add(x);
      if (Intersector.intersectRayBounds(y, new BoundingBox(v3(), v3()), x)) add(x);
      if (Intersector.intersectRayTriangle(y, v3(), v3(), v3(), x)) add(x);
      add(Intersector.intersectLinePlane(value(), value(), value(), value(), value(), value(), p, x));
      add(x);
    }
    group("plane");
    for (int i = 0; i < N; i++) {
      Plane p = new Plane(v3(), v3(), v3());
      add(p.normal);
      add(p.d);
      add(p.distance(v3()));
      p.set(v3(), v3().nor());
      add(p.d);
      p = new Plane(v3(), v3());
      add(p.normal);
      add(p.d);
    }
    group("box");
    for (int i = 0; i < N; i++) {
      BoundingBox k = new BoundingBox(v3(), v3());
      add(k.getCenter(new Vector3()));
      add(k.getDimensions(new Vector3()));
      k.mul(m4());
      add(k.min);
      add(k.max);
      k.ext(v3());
      add(k.max);
      k.ext(v3(), 1.7f);
      add(k.min);
      add(k.getCenterX());
      add(k.getWidth());
      Ray y = new Ray(v3(), v3());
      y.mul(m4());
      add(y.origin);
      add(y.direction);
      add(y.getEndPoint(new Vector3(), value()));
      Segment g = new Segment(v3(), v3());
      add(g.len());
      add(g.len2());
      Sphere h = new Sphere(v3(), Math.abs(value()));
      add(h.volume());
      add(h.surfaceArea());
    }
    group("paths");
    for (int i = 0; i < N; i++) {
      float t = r.nextFloat();
      Bezier<Vector2> z = new Bezier<Vector2>(v2(), v2(), v2(), v2());
      add(z.valueAt(new Vector2(), t));
      add(z.derivativeAt(new Vector2(), t));
      add(z.approximate(v2()));
      add(z.approxLength(9));
      add(new Bezier<Vector2>(v2(), v2(), v2()).valueAt(new Vector2(), t));
      BSpline<Vector2> s = new BSpline<Vector2>(new Vector2[] {v2(), v2(), v2(), v2(), v2()}, 3, true);
      add(s.valueAt(new Vector2(), t));
      add(s.derivativeAt(new Vector2(), t));
      add(s.approximate(v2()));
      CatmullRomSpline<Vector2> c =
          new CatmullRomSpline<Vector2>(new Vector2[] {v2(), v2(), v2(), v2(), v2()}, false);
      add(c.valueAt(new Vector2(), t));
      add(c.derivativeAt(new Vector2(), t));
      add(c.approximate(v2()));
      add(c.approxLength(7));
    }
    Interpolation[] all = {Interpolation.linear, Interpolation.smooth, Interpolation.smooth2,
        Interpolation.smoother, Interpolation.fade, Interpolation.pow2, Interpolation.pow2In,
        Interpolation.pow2Out, Interpolation.pow2InInverse, Interpolation.pow2OutInverse, Interpolation.pow3,
        Interpolation.pow3In, Interpolation.pow3Out, Interpolation.pow3InInverse,
        Interpolation.pow3OutInverse, Interpolation.pow4, Interpolation.pow5Out, Interpolation.sine,
        Interpolation.sineIn, Interpolation.sineOut, Interpolation.exp10, Interpolation.exp10In,
        Interpolation.exp10Out, Interpolation.exp5, Interpolation.exp5In, Interpolation.exp5Out,
        Interpolation.circle, Interpolation.circleIn, Interpolation.circleOut, Interpolation.elastic,
        Interpolation.elasticIn, Interpolation.elasticOut, Interpolation.swing, Interpolation.swingIn,
        Interpolation.swingOut, Interpolation.bounce, Interpolation.bounceIn, Interpolation.bounceOut};
    for (int k = 0; k < all.length; k++) {
      group("interp" + k);
      for (int i = 0; i < N; i++) {
        add(all[k].apply(r.nextFloat()));
        add(all[k].apply(value(), value(), r.nextFloat()));
      }
    }
    group("mathutils");
    for (int i = 0; i < N; i++) {
      add(MathUtils.sin(value()));
      add(MathUtils.cos(value()));
      add(MathUtils.sinDeg(value() * 20));
      add(MathUtils.cosDeg(value() * 20));
      add(MathUtils.tan(value()));
      add(MathUtils.tanDeg(value()));
      add(MathUtils.atan2(value(), value()));
      add(MathUtils.atan2Deg(value(), value()));
      add(MathUtils.atan2Deg360(value(), value()));
      add(MathUtils.atan(value()));
      add(MathUtils.acos(r.nextFloat()));
      add(MathUtils.asin(-r.nextFloat()));
      add(MathUtils.acosDeg(r.nextFloat()));
      add(MathUtils.lerp(value(), value(), value()));
      add(MathUtils.map(value(), value(), value(), value(), value()));
      add(MathUtils.norm(value(), value(), value()));
      add(MathUtils.lerpAngle(value(), value(), r.nextFloat()));
      add(MathUtils.lerpAngleDeg(value() * 20, value() * 20, r.nextFloat()));
      add(MathUtils.log(3.3f, Math.abs(value())));
      add(MathUtils.log2(Math.abs(value())));
    }
    group("color");
    for (int i = 0; i < N; i++) {
      Color c = new Color(r.nextFloat(), r.nextFloat(), r.nextFloat(), r.nextFloat()),
            d = new Color(r.nextFloat(), r.nextFloat(), r.nextFloat(), r.nextFloat());
      float[] hsv = c.toHsv(new float[3]);
      add(hsv);
      add(c.toFloatBits());
      c.lerp(d, 0.3f);
      add(c.r);
      add(c.g);
      c.mul(d);
      add(c.b);
      add(c.a);
      c.fromHsv(value() * 18, r.nextFloat(), r.nextFloat());
      add(c.r);
      add(c.g);
      add(c.b);
      c.premultiplyAlpha();
      add(c.r);
    }
    group("stats");
    WindowedMean w = new WindowedMean(5);
    FloatCounter fc = new FloatCounter(5);
    for (int i = 0; i < N; i++) {
      float x = value();
      w.addValue(x);
      fc.put(x);
      add(w.getMean());
      add(w.standardDeviation());
      add(w.getLowest());
      add(fc.average);
      add(fc.total);
      add(fc.value);
    }
    group("hull");
    for (int i = 0; i < 8; i++) {
      float[] p = new float[24];
      for (int k = 0; k < 24; k++) p[k] = value();
      add(new ConvexHull().computePolygon(p, false).toArray());
      for (short x : new DelaunayTriangulator().computeTriangles(p, false).toArray()) add(x);
      for (short x : new EarClippingTriangulator().computeTriangles(p).toArray()) add(x);
    }
    group("random");
    for (int i = 0; i < N; i++) {
      add(r.nextFloat());
      add((float) r.nextDouble());
      add(MathUtils.isEqual(value(), value(), 5) ? 1 : 0);
      add(r.nextInt(100));
    }
    if (none.length > 9)
      for (int i = 0; i < 6; i++) {
        com.badlogic.gdx.graphics.PerspectiveCamera c =
            new com.badlogic.gdx.graphics.PerspectiveCamera(67, 800, 600);
        c.position.set(v3());
        c.lookAt(v3());
        c.rotate(value(), 0, 1, 0);
        c.translate(value(), value(), value());
        c.update();
        add(c.combined.val);
        add(c.invProjectionView.val);
        add(c.frustum.planes[2].normal);
        add(c.frustum.planes[4].d);
        add(c.project(v3(), 0, 0, 800, 600));
        add(c.unproject(v3(), 0, 0, 800, 600));
        com.badlogic.gdx.graphics.OrthographicCamera o =
            new com.badlogic.gdx.graphics.OrthographicCamera(8.3f, 6.1f);
        o.zoom = 1.3f;
        o.rotate(value());
        o.update();
        add(o.combined.val);
      }
  }
  public static void main(String[] s) {
    two();
    three();
    rest();
    shapes(s);
    group("");
  }
}
