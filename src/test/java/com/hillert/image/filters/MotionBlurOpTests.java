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

import java.awt.image.BufferedImage;

import com.jhlabs.image.MotionBlurOp;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Timeout.ThreadMode;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class MotionBlurOpTests {

	@Test
	@Timeout(value = 5, threadMode = ThreadMode.SEPARATE_THREAD)
	void finishesForDistancesBeyondTheLargestPositiveIntPowerOfTwo() {
		BufferedImage source = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
		source.setRGB(0, 0, 0xff2188aa);
		MotionBlurOp filter = new MotionBlurOp();
		for (float distance : new float[] {Math.nextUp(0x1.0p30f), Float.MAX_VALUE}) {
			filter.setDistance(distance);
			assertThat(filter.filter(source, null).getRGB(0, 0)).isEqualTo(0xff2188aa);
		}
	}

	@Test
	void zeroMotionCopiesIntoTheSuppliedDestination() {
		BufferedImage source = new BufferedImage(2, 1, BufferedImage.TYPE_INT_ARGB);
		source.setRGB(0, 0, 0xff112233);
		source.setRGB(1, 0, 0xffcc2255);
		BufferedImage destination = new BufferedImage(2, 1, BufferedImage.TYPE_INT_ARGB);
		assertThat(new MotionBlurOp().filter(source, destination)).isSameAs(destination);
		assertThat(destination.getRGB(0, 0, 2, 1, null, 0, 2)).containsExactly(0xff112233, 0xffcc2255);
	}

	@Test
	void rejectsNonFiniteMotion() {
		BufferedImage source = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
		MotionBlurOp filter = new MotionBlurOp();
		filter.setDistance(Float.POSITIVE_INFINITY);
		assertThatIllegalArgumentException().isThrownBy(() -> filter.filter(source, null));
		filter.setDistance(4);
		filter.setAngle(Float.NaN);
		assertThatIllegalArgumentException().isThrownBy(() -> filter.filter(source, null));
	}

}
