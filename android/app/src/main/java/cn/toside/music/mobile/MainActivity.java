package cn.toside.music.mobile;

import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.EditText;

import com.reactnativenavigation.NavigationActivity;

import java.util.WeakHashMap;

public class MainActivity extends NavigationActivity {
    /** Views we decorated so their original foreground can be restored on blur. */
    private final WeakHashMap<View, Drawable> savedForegrounds = new WeakHashMap<>();
    private View highlightedView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (isTelevision()) {
            installTvFocusHighlight();
        }
    }

    private boolean isTelevision() {
        Configuration config = getResources().getConfiguration();
        int uiMode = config.uiMode & Configuration.UI_MODE_TYPE_MASK;
        if (uiMode == Configuration.UI_MODE_TYPE_TELEVISION) return true;
        return getPackageManager().hasSystemFeature("android.software.leanback");
    }

    /**
     * Remote-control (D-pad) focus highlight. React Native renders no focus state on Android,
     * so TV users cannot see which button is selected. This listener draws a rounded ring
     * (or a slight zoom for text inputs) on whatever interactive view currently holds focus.
     */
    private void installTvFocusHighlight() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return;
        final float density = getResources().getDisplayMetrics().density;
        final View decor = getWindow().getDecorView();
        decor.getViewTreeObserver().addOnGlobalFocusChangeListener(
            new ViewTreeObserver.OnGlobalFocusChangeListener() {
                @Override
                public void onGlobalFocusChanged(View oldFocus, View newFocus) {
                    clearHighlight();
                    if (newFocus != null && isInteractive(newFocus)) {
                        applyHighlight(newFocus, density);
                    }
                }
            });
    }

    private boolean isInteractive(View view) {
        return view.isClickable() || view instanceof EditText;
    }

    private void clearHighlight() {
        View view = highlightedView;
        if (view == null) return;
        highlightedView = null;
        view.setScaleX(1f);
        view.setScaleY(1f);
        view.setElevation(0f);
        if (savedForegrounds.containsKey(view)) {
            view.setForeground(savedForegrounds.remove(view));
        } else if (!(view instanceof EditText)) {
            view.setForeground(null);
        }
    }

    private void applyHighlight(View view, float density) {
        highlightedView = view;
        if (view instanceof EditText) {
            view.setScaleX(1.04f);
            view.setScaleY(1.04f);
            view.setElevation(8f * density);
            return;
        }
        savedForegrounds.put(view, view.getForeground());
        GradientDrawable ring = new GradientDrawable();
        ring.setShape(GradientDrawable.RECTANGLE);
        ring.setCornerRadius(8f * density);
        ring.setColor(Color.argb(40, 255, 255, 255));
        ring.setStroke(Math.max(2, (int) (2.5f * density)), Color.rgb(150, 130, 255));
        view.setForeground(ring);
        view.setScaleX(1.045f);
        view.setScaleY(1.045f);
        view.setElevation(10f * density);
    }
}
