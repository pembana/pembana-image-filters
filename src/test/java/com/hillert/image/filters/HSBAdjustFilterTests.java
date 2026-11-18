/*
 * MIT License
 *
 * Copyright (c) 2026 Gunnar Hillert
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 *
 */
package com.hillert.image.filters;

import com.jhlabs.image.HSBAdjustFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Timeout.ThreadMode;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class HSBAdjustFilterTests {

	@Test
	void wrapsNegativeHueInTurnsAndPreservesAlpha() {
		HSBAdjustFilter filter = new HSBAdjustFilter(-0.25f, 0, 0);
		assertThat(filter.filterRGB(0, 0, 0x56ff0000)).isEqualTo(0x568000ff);
		filter.setHFactor(2.75f);
		assertThat(filter.filterRGB(0, 0, 0x56ff0000)).isEqualTo(0x568000ff);
		assertThat(filter.getHFactor()).isEqualTo(2.75f);
	}

	@Test
	@Timeout(value = 5, threadMode = ThreadMode.SEPARATE_THREAD)
	void largeWholeTurnsPreserveTheOriginalHue() {
		HSBAdjustFilter filter = new HSBAdjustFilter();
		for (float hue : new float[] {-Float.MAX_VALUE, Float.MAX_VALUE}) {
			filter.setHFactor(hue);
			assertThat(filter.filterRGB(0, 0, 0x568033cc)).isEqualTo(0x568033cc);
		}
	}

	@Test
	void rejectsNonFiniteHueWhenConfigured() {
		HSBAdjustFilter filter = new HSBAdjustFilter(0.25f, 0, 0);
		assertThatIllegalArgumentException().isThrownBy(() -> filter.setHFactor(Float.NEGATIVE_INFINITY));
		assertThatIllegalArgumentException().isThrownBy(() -> new HSBAdjustFilter(Float.NaN, 0, 0));
		assertThat(filter.getHFactor()).isEqualTo(0.25f);
	}

}
