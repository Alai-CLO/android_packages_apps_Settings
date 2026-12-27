/*
 * Copyright (C) 2026 Alai CLO
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.android.settings.logo;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemProperties;
import android.view.Choreographer;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.util.Random;

/**
 * Alai CLO Easter egg: displays the folded-ribbon Alai emblem and launches
 * the retro pixel space shooter on either a long-press or 5 rapid taps on
 * the emblem.
 */
public class PlatLogoActivity extends Activity {

    private LogoView mLogoView;
    private SpaceShooterView mGameView;
    private boolean mInGame;
    private OnBackInvokedCallback mBackCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mLogoView = new LogoView(this, this::launchGame);
        setContentView(mLogoView);
        hideSystemBars();

        mBackCallback = () -> {
            if (mInGame) {
                returnToLogo();
            } else {
                finish();
            }
        };
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, mBackCallback);
    }

    private void hideSystemBars() {
        WindowInsetsController controller = getWindow().getInsetsController();
        if (controller != null) {
            controller.hide(WindowInsets.Type.systemBars());
            controller.setSystemBarsBehavior(
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        }
    }

    private void launchGame() {
        if (mInGame) return;
        mInGame = true;
        mLogoView.pause();
        if (mGameView == null) {
            mGameView = new SpaceShooterView(this, this::returnToLogo);
        }
        mGameView.resetToTitle();
        setContentView(mGameView);
        hideSystemBars();
        mGameView.resume();
    }

    private void returnToLogo() {
        if (!mInGame) return;
        mInGame = false;
        if (mGameView != null) {
            mGameView.pause();
        }
        mLogoView.resetState();
        setContentView(mLogoView);
        hideSystemBars();
        mLogoView.resume();
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemBars();
        if (mInGame && mGameView != null) {
            mGameView.resume();
        } else if (mLogoView != null) {
            mLogoView.resume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mLogoView != null) {
            mLogoView.pause();
        }
        if (mGameView != null) {
            mGameView.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mBackCallback != null) {
            getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(mBackCallback);
        }
        if (mLogoView != null) {
            mLogoView.destroy();
        }
        if (mGameView != null) {
            mGameView.destroy();
        }
    }

    private static final class LogoView extends View implements Choreographer.FrameCallback {

        private static final int TAPS_TO_LAUNCH = 5;
        private static final long TAP_RESET_MS = 1500L;
        private static final long LONG_PRESS_MS = 600L;
        private static final long WARP_DURATION_MS = 280L;
        private static final int STAR_COUNT = 64;

        // Canonical Alai folded-ribbon 'A' geometry (height = 1.0, centered at 0,0).
        private static final float STROKE_NORM = 0.11533f;
        private static final float GAP_NORM = 0.03505f;
        private static final float APEX_CX = 0.00000f, APEX_CY = -0.32474f, APEX_R = 0.11760f;
        private static final float APEX_A1 = -22.880f, APEX_SWEEP = -134.241f;
        private static final float BL_CX = -0.28090f, BL_CY = 0.32926f, BL_R = 0.11307f;
        private static final float BL_A1 = -157.120f, BL_SWEEP = -140.669f;
        private static final float RC_CX = -0.06122f, RC_CY = 0.00132f, RC_R = 0.30077f;
        private static final float RC_A1 = 62.211f, RC_SWEEP = -85.091f;
        private static final float BR_CX = 0.28090f, BR_CY = 0.32926f, BR_R = 0.11307f;
        private static final float BR_A1 = -22.880f, BR_SWEEP = 140.669f;
        private static final float TAIL_SX = 0.26425f, TAIL_SY = -0.00102f;
        private static final float TAIL_EX = 0.04401f, TAIL_EY = 0.33224f;
        private static final float SHADOW_UX0 = 0.30869f, SHADOW_UY0 = 0.04672f;
        private static final float SHADOW_UX1 = 0.40819f, SHADOW_UY1 = 0.32261f;
        private static final float SHADOW_LX0 = 0.09611f, SHADOW_LY0 = 0.34070f;
        private static final float SHADOW_LX1 = 0.27703f, SHADOW_LY1 = 0.42212f;

        private final Runnable mOnTrigger;
        private final Handler mHandler = new Handler(Looper.getMainLooper());
        private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint mGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint mLogoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint mCutPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint mShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint mSheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint mRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint mWordBoldPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint mWordLightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint mVerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final Path mFrontPath = new Path();
        private final Path mTailPath = new Path();
        private final RectF mArcRect = new RectF();
        private final RectF mOval = new RectF();
        private final Matrix mSheenMatrix = new Matrix();

        private LinearGradient mShadowUpper;
        private LinearGradient mShadowLower;
        private LinearGradient mSheenShader;
        private RadialGradient mAmbientGlow;

        private final float[] mStarX = new float[STAR_COUNT];
        private final float[] mStarY = new float[STAR_COUNT];
        private final float[] mStarSpeed = new float[STAR_COUNT];
        private final float[] mStarAlpha = new float[STAR_COUNT];

        private final String mVersion;
        private int mWidth;
        private int mHeight;
        private float mDensity;
        private float mEmblemSize;
        private float mEmblemRadius;

        private boolean mRunning;
        private long mLastFrameNs;
        private float mTime;

        private int mTapCount;
        private long mLastTapMs;
        private float mPulse;
        private float mRipple;

        private boolean mHolding;
        private float mHoldProgress;
        private boolean mWarping;
        private float mWarpProgress;

        private final Runnable mResetTapRunnable = () -> mTapCount = 0;

        LogoView(Context context, Runnable onTrigger) {
            super(context);
            mOnTrigger = onTrigger;
            mDensity = context.getResources().getDisplayMetrics().density;
            String ver = SystemProperties.get("ro.alai.build.version", "");
            if (ver.isEmpty()) {
                ver = SystemProperties.get("ro.lunaris.build.version", "");
            }
            mVersion = ver.isEmpty() ? "CLO" : "v" + ver;

            mLogoPaint.setStyle(Paint.Style.STROKE);
            mLogoPaint.setStrokeJoin(Paint.Join.ROUND);

            mCutPaint.setStyle(Paint.Style.STROKE);
            mCutPaint.setStrokeJoin(Paint.Join.ROUND);
            mCutPaint.setStrokeCap(Paint.Cap.ROUND);
            mCutPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));

            mShadowPaint.setStyle(Paint.Style.STROKE);
            mShadowPaint.setStrokeJoin(Paint.Join.ROUND);
            mShadowPaint.setStrokeCap(Paint.Cap.BUTT);
            mShadowPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));

            mSheenPaint.setStyle(Paint.Style.FILL);
            mSheenPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));

            mRingPaint.setStyle(Paint.Style.STROKE);
            mRingPaint.setStrokeCap(Paint.Cap.ROUND);

            mWordBoldPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            mWordLightPaint.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
            mVerPaint.setTextAlign(Paint.Align.CENTER);
            mVerPaint.setTypeface(Typeface.MONOSPACE);

            // Build canonical normalized Alai 'A' paths once.
            mArcRect.set(APEX_CX - APEX_R, APEX_CY - APEX_R, APEX_CX + APEX_R, APEX_CY + APEX_R);
            mFrontPath.arcTo(mArcRect, APEX_A1, APEX_SWEEP, true);
            mArcRect.set(BL_CX - BL_R, BL_CY - BL_R, BL_CX + BL_R, BL_CY + BL_R);
            mFrontPath.arcTo(mArcRect, BL_A1, BL_SWEEP, false);
            mArcRect.set(RC_CX - RC_R, RC_CY - RC_R, RC_CX + RC_R, RC_CY + RC_R);
            mFrontPath.arcTo(mArcRect, RC_A1, RC_SWEEP, false);
            mFrontPath.close();

            mTailPath.moveTo(TAIL_SX, TAIL_SY);
            mArcRect.set(BR_CX - BR_R, BR_CY - BR_R, BR_CX + BR_R, BR_CY + BR_R);
            mTailPath.arcTo(mArcRect, BR_A1, BR_SWEEP, false);
            mTailPath.lineTo(TAIL_EX, TAIL_EY);

            mShadowUpper = new LinearGradient(
                    SHADOW_UX0, SHADOW_UY0, SHADOW_UX1, SHADOW_UY1,
                    new int[]{0x8A000000, 0x3D000000, 0x0A000000, 0x00000000},
                    new float[]{0f, 0.38f, 0.76f, 1f},
                    Shader.TileMode.CLAMP);
            mShadowLower = new LinearGradient(
                    SHADOW_LX0, SHADOW_LY0, SHADOW_LX1, SHADOW_LY1,
                    new int[]{0x85000000, 0x38000000, 0x0A000000, 0x00000000},
                    new float[]{0f, 0.38f, 0.76f, 1f},
                    Shader.TileMode.CLAMP);

            mSheenShader = new LinearGradient(
                    -0.36f, -0.36f, 0.36f, 0.36f,
                    new int[]{0x00FFFFFF, 0x00FFFFFF, 0x45B8DCFF, 0x99FFFFFF, 0x45B8DCFF, 0x00FFFFFF, 0x00FFFFFF},
                    new float[]{0f, 0.30f, 0.44f, 0.50f, 0.56f, 0.70f, 1f},
                    Shader.TileMode.CLAMP);
            mSheenPaint.setShader(mSheenShader);

            Random rng = new Random(1337L);
            for (int i = 0; i < STAR_COUNT; i++) {
                mStarX[i] = rng.nextFloat();
                mStarY[i] = rng.nextFloat();
                mStarSpeed[i] = 0.012f + rng.nextFloat() * 0.045f;
                mStarAlpha[i] = 0.16f + rng.nextFloat() * 0.56f;
            }
        }

        void resetState() {
            mTapCount = 0;
            mHolding = false;
            mHoldProgress = 0f;
            mWarping = false;
            mWarpProgress = 0f;
            mPulse = 0f;
            mRipple = 0f;
            mHandler.removeCallbacks(mResetTapRunnable);
        }

        void resume() {
            if (mRunning) return;
            mRunning = true;
            mLastFrameNs = 0L;
            Choreographer.getInstance().postFrameCallback(this);
        }

        void pause() {
            if (!mRunning) return;
            mRunning = false;
            mHolding = false;
            Choreographer.getInstance().removeFrameCallback(this);
        }

        void destroy() {
            pause();
            mHandler.removeCallbacksAndMessages(null);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            mWidth = w;
            mHeight = h;
            mEmblemSize = Math.min(w, h) * 0.30f;
            mEmblemRadius = mEmblemSize * 0.52f;

            float cx = w * 0.5f;
            float cy = h * 0.45f;
            mAmbientGlow = new RadialGradient(
                    cx, cy, mEmblemSize * 1.65f,
                    new int[]{0x383E78C8, 0x18254A8A, 0x0004070D},
                    new float[]{0f, 0.48f, 1f},
                    Shader.TileMode.CLAMP);
            mGlowPaint.setShader(mAmbientGlow);
        }

        @Override
        public void doFrame(long frameTimeNanos) {
            if (!mRunning) return;
            float dt = mLastFrameNs == 0L ? 0.016f
                    : Math.min(0.05f, (frameTimeNanos - mLastFrameNs) / 1_000_000_000f);
            mLastFrameNs = frameTimeNanos;
            mTime += dt;

            float warpMult = mWarping ? (1f + mWarpProgress * 22f) : 1f;
            for (int i = 0; i < STAR_COUNT; i++) {
                mStarY[i] += mStarSpeed[i] * dt * warpMult;
                if (mStarY[i] > 1.02f) {
                    mStarY[i] -= 1.04f;
                }
            }

            if (mPulse > 0f) {
                mPulse = Math.max(0f, mPulse - dt * 3.6f);
            }
            if (mRipple > 0f) {
                mRipple = Math.max(0f, mRipple - dt * 1.8f);
            }

            if (mHolding && !mWarping) {
                mHoldProgress = Math.min(1f, mHoldProgress + dt * 1000f / LONG_PRESS_MS);
                if (mHoldProgress >= 1f) {
                    mHolding = false;
                    beginWarp();
                }
            } else if (!mWarping && mHoldProgress > 0f) {
                mHoldProgress = Math.max(0f, mHoldProgress - dt * 4f);
            }

            if (mWarping) {
                mWarpProgress = Math.min(1f, mWarpProgress + dt * 1000f / WARP_DURATION_MS);
                if (mWarpProgress >= 1f) {
                    mWarping = false;
                    mOnTrigger.run();
                    return;
                }
            }

            invalidate();
            Choreographer.getInstance().postFrameCallback(this);
        }

        private void beginWarp() {
            mWarping = true;
            mWarpProgress = 0f;
            mHandler.removeCallbacks(mResetTapRunnable);
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        }

        private boolean hitEmblem(float x, float y) {
            float dx = x - mWidth * 0.5f;
            float dy = y - mHeight * 0.45f;
            float r = mEmblemRadius * 1.55f;
            return dx * dx + dy * dy <= r * r;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (mWarping) return true;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (hitEmblem(event.getX(), event.getY())) {
                        mHolding = true;
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (mHolding) {
                        mHolding = false;
                        if (mHoldProgress < 0.85f && hitEmblem(event.getX(), event.getY())) {
                            long now = System.currentTimeMillis();
                            if (now - mLastTapMs > TAP_RESET_MS) {
                                mTapCount = 0;
                            }
                            mLastTapMs = now;
                            mTapCount++;
                            mPulse = 1f;
                            mRipple = 1f;
                            mHandler.removeCallbacks(mResetTapRunnable);
                            mHandler.postDelayed(mResetTapRunnable, TAP_RESET_MS);
                            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                            if (mTapCount >= TAPS_TO_LAUNCH) {
                                mTapCount = 0;
                                beginWarp();
                            }
                        }
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    mHolding = false;
                    return true;
                default:
                    return true;
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(0xFF04070D);
            if (mWidth == 0 || mHeight == 0) return;

            float cx = mWidth * 0.5f;
            float cy = mHeight * 0.45f;
            float uiAlpha = mWarping ? (1f - mWarpProgress) : 1f;

            // Drifting starfield (stretches into warp streaks on launch).
            float streak = mWarping ? mWarpProgress * 28f * mDensity : 0f;
            for (int i = 0; i < STAR_COUNT; i++) {
                float sx = mStarX[i] * mWidth;
                float sy = mStarY[i] * mHeight;
                float twinkle = 0.72f + 0.28f * (float) Math.sin(mTime * 2.0f + i * 1.7f);
                int alpha = Math.min(255, (int) (mStarAlpha[i] * twinkle * 255f));
                mPaint.setColor(Color.argb(alpha, 206, 224, 248));
                float sz = (i % 5 == 0 ? 2.1f : 1.25f) * mDensity;
                if (streak > 0.5f) {
                    canvas.drawRect(sx - sz * 0.5f, sy - streak, sx + sz * 0.5f, sy + sz * 0.5f,
                            mPaint);
                } else {
                    canvas.drawRect(sx - sz * 0.5f, sy - sz * 0.5f, sx + sz * 0.5f, sy + sz * 0.5f,
                            mPaint);
                }
            }

            // Ambient deep-blue halo behind the Alai emblem (borderless).
            if (mAmbientGlow != null) {
                float glowAlpha = (0.85f + 0.15f * (float) Math.sin(mTime * 1.3f) + mPulse * 0.2f)
                        * uiAlpha;
                mGlowPaint.setAlpha(Math.min(255, (int) (255f * glowAlpha)));
                canvas.drawCircle(cx, cy, mEmblemSize * 1.65f, mGlowPaint);
            }

            float breathe = 1f + 0.022f * (float) Math.sin(mTime * 1.55f);
            float warpScale = mWarping ? (1f - mWarpProgress * 0.82f) : 1f;
            float size = mEmblemSize * breathe * (1f + mPulse * 0.08f) * warpScale;
            float floatY = (float) Math.sin(mTime * 1.15f) * 3.5f * mDensity;
            float emblemCy = cy + floatY;

            // Tap ripple rings radiating outward.
            if (mRipple > 0.01f && !mWarping) {
                float rp = 1f - mRipple;
                mRingPaint.setStrokeWidth((2.4f * mRipple + 0.5f) * mDensity);
                mRingPaint.setColor(Color.argb((int) (mRipple * 175f), 178, 216, 255));
                canvas.drawCircle(cx, emblemCy, mEmblemRadius * (1.12f + rp * 0.95f), mRingPaint);
                if (rp > 0.12f) {
                    float rp2 = rp - 0.12f;
                    mRingPaint.setStrokeWidth((1.4f * mRipple + 0.4f) * mDensity);
                    mRingPaint.setColor(Color.argb((int) (mRipple * 105f), 130, 186, 245));
                    canvas.drawCircle(cx, emblemCy, mEmblemRadius * (1.0f + rp2 * 0.80f), mRingPaint);
                }
            }

            // Long-press charge / tap-progress arc (only visible when interacting).
            float progress = Math.max(mHoldProgress, (float) mTapCount / TAPS_TO_LAUNCH);
            if (progress > 0.01f && !mWarping) {
                mRingPaint.setStrokeWidth(2.6f * mDensity);
                mRingPaint.setColor(Color.argb((int) (220f * uiAlpha), 146, 206, 255));
                float arcR = mEmblemRadius * 1.46f;
                mOval.set(cx - arcR, emblemCy - arcR, cx + arcR, emblemCy + arcR);
                canvas.drawArc(mOval, -90f, progress * 360f, false, mRingPaint);
            }

            // Folded-ribbon Alai 'A' rendered in an isolated layer for clean alpha cutout + sheen.
            float layerPad = size * 0.72f;
            int saved = canvas.saveLayer(
                    cx - layerPad, emblemCy - layerPad,
                    cx + layerPad, emblemCy + layerPad, null);
            canvas.translate(cx, emblemCy);
            canvas.scale(size, size);

            int alphaInt = (int) (uiAlpha * 255f);
            // 1. Back tail
            mLogoPaint.setStrokeCap(Paint.Cap.BUTT);
            mLogoPaint.setStrokeWidth(STROKE_NORM);
            mLogoPaint.setColor(Color.argb(alphaInt, 246, 249, 255));
            canvas.drawPath(mTailPath, mLogoPaint);

            // 2. Fold cast shadows strictly onto the back tail
            mShadowPaint.setStrokeWidth(STROKE_NORM);
            mShadowPaint.setAlpha(alphaInt);
            mShadowPaint.setShader(mShadowUpper);
            canvas.drawPath(mTailPath, mShadowPaint);
            mShadowPaint.setShader(mShadowLower);
            canvas.drawPath(mTailPath, mShadowPaint);

            // 3. Transparent crossing gap separating front loop from back tail (zero black halo)
            mCutPaint.setStrokeWidth(STROKE_NORM + GAP_NORM * 2.0f);
            canvas.drawPath(mFrontPath, mCutPaint);

            // 4. Front loop
            mLogoPaint.setStrokeCap(Paint.Cap.ROUND);
            mLogoPaint.setStrokeWidth(STROKE_NORM);
            mLogoPaint.setColor(Color.argb(alphaInt, 250, 252, 255));
            canvas.drawPath(mFrontPath, mLogoPaint);

            // 5. Subtle travelling specular sheen clipped strictly to ribbon alpha
            float cycle = (mTime * 0.34f) % 1.0f;
            if (cycle < 0.65f && uiAlpha > 0.05f) {
                float p = cycle / 0.65f;
                float shift = -0.95f + p * 1.90f;
                mSheenMatrix.setTranslate(shift, shift * 0.55f);
                mSheenShader.setLocalMatrix(mSheenMatrix);
                mSheenPaint.setAlpha((int) (uiAlpha * 210f));
                canvas.drawRect(-0.7f, -0.7f, 0.7f, 0.7f, mSheenPaint);
            }

            canvas.restoreToCount(saved);

            // Wordmark below emblem: "ALAI" (medium) + "CLO" (light), paired together cleanly.
            float textY = cy + mEmblemSize * 0.74f;
            float textSize = 18f * mDensity;
            mWordBoldPaint.setTextSize(textSize);
            mWordBoldPaint.setLetterSpacing(0.28f);
            mWordBoldPaint.setColor(Color.argb((int) (uiAlpha * 240f), 240, 246, 255));

            mWordLightPaint.setTextSize(textSize);
            mWordLightPaint.setLetterSpacing(0.28f);
            mWordLightPaint.setColor(Color.argb((int) (uiAlpha * 175f), 178, 202, 232));

            String wLeft = "ALAI";
            String wRight = "CLO";
            float gapPx = 8f * mDensity;
            float wL = mWordBoldPaint.measureText(wLeft);
            float wR = mWordLightPaint.measureText(wRight);
            float startX = cx - (wL + gapPx + wR) * 0.5f;
            canvas.drawText(wLeft, startX, textY, mWordBoldPaint);
            canvas.drawText(wRight, startX + wL + gapPx, textY, mWordLightPaint);

            mVerPaint.setColor(Color.argb((int) (uiAlpha * 120f), 160, 190, 224));
            mVerPaint.setTextSize(11.5f * mDensity);
            mVerPaint.setLetterSpacing(0.22f);
            canvas.drawText(mVersion, cx, textY + 22f * mDensity, mVerPaint);
        }
    }
}
