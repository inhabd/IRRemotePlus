package org.twinone.irremote.ui;

import android.content.Context;
import android.widget.ScrollView;

/** Pass the available viewport to the orbit before measuring scrollable content. */
@android.annotation.SuppressLint("ViewConstructor") // Programmatic viewport/cluster dependency.
public final class OrbitRemoteScroll extends ScrollView {
    private final NavigationCluster orbit;
    public OrbitRemoteScroll(Context context,NavigationCluster orbit) {
        super(context); this.orbit=orbit; setBackgroundColor(0xff303030);
    }
    @Override protected void onMeasure(int widthSpec,int heightSpec) {
        orbit.setViewportHeight(MeasureSpec.getSize(heightSpec)-getPaddingTop()-getPaddingBottom());
        super.onMeasure(widthSpec,heightSpec);
    }
}
