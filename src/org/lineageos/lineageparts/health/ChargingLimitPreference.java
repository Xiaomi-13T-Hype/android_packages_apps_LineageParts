/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.lineageparts.health;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;

import androidx.preference.PreferenceViewHolder;

import com.android.settingslib.widget.SliderPreference;

import com.google.android.material.slider.LabelFormatter;
import com.google.android.material.slider.Slider;

import lineageos.health.HealthInterface;

import org.lineageos.lineageparts.R;

public class ChargingLimitPreference extends SliderPreference
        implements Slider.OnSliderTouchListener {
    private static final String TAG = ChargingLimitPreference.class.getSimpleName();
    private static final int MIN_LIMIT = 80;
    private static final int MAX_LIMIT = 101;

    private Slider mSlider;

    private TextView mChargingLimitValue;

    private final HealthInterface mHealthInterface;

    public ChargingLimitPreference(final Context context, final AttributeSet attrs) {
        super(context, attrs);

        mHealthInterface = HealthInterface.getInstance(context);
    }

    @Override
    public void onBindViewHolder(final PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);

        mChargingLimitValue = (TextView) holder.findViewById(android.R.id.summary);
        mChargingLimitValue.setVisibility(View.VISIBLE);

        mSlider = (Slider) holder.findViewById(R.id.slider);
        mSlider.addOnSliderTouchListener(this);
        mSlider.addOnChangeListener((s, value, fromUser) -> updateValue((int) value));
        mSlider.setLabelBehavior(LabelFormatter.LABEL_FLOATING);
        mSlider.setStepSize(1);
        mSlider.setTickVisible(false);
        mSlider.setValueFrom(MIN_LIMIT);
        mSlider.setValueTo(MAX_LIMIT);

        int currLimit = getSetting();
        if (currLimit < MIN_LIMIT) {
            currLimit = MIN_LIMIT;
        } else if (currLimit > MAX_LIMIT) {
            currLimit = MAX_LIMIT;
        }
        mSlider.setValue(currLimit);
        updateValue(currLimit);
    }

    @Override
    public void onStartTrackingTouch(final Slider slider) {
    }

    @Override
    public void onStopTrackingTouch(final Slider slider) {
        final int newLimit = (int) slider.getValue();

        setSetting(newLimit);
        updateValue(newLimit);
    }

    public void setValue(final int value) {
        if (mSlider != null) {
            int clampedValue = Math.max(MIN_LIMIT, Math.min(MAX_LIMIT, value));
            mSlider.setValue(clampedValue);
            updateValue(clampedValue);
        } else {
            updateValue(value);
        }
    }

    protected int getSetting() {
        return mHealthInterface.getLimit();
    }

    protected void setSetting(final int chargingLimit) {
        mHealthInterface.setLimit(chargingLimit);
    }

    private void updateValue(final int value) {
        if (value > 0 && mChargingLimitValue != null) {
            if (value >= 101) {
                mChargingLimitValue.setText(R.string.charging_control_limit_unlimited);
            } else {
                mChargingLimitValue.setText(
                        getContext().getString(R.string.charging_control_limit_summary, value));
            }
        }
    }
}
