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

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import com.jhlabs.image.ScaleFilter;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ScaleFilterTests {

	@Test
	void allocatesThumbnailDimensionsAndAveragesTheEntireSourceArea() {
		BufferedImage source = new BufferedImage(4, 1, BufferedImage.TYPE_INT_ARGB);
		source.setRGB(0, 0, 4, 1, new int[] { -1, 0xff000000, 0xff000000, 0xff000000 }, 0, 4);
		ScaleFilter filter = new ScaleFilter(1, 1);
		BufferedImage scaled = filter.filter(source, null);
		assertThat(filter.getBounds2D(source)).isEqualTo(new Rectangle(0, 0, 1, 1));
		assertThat(scaled.getWidth()).isEqualTo(1);
		assertThat(scaled.getHeight()).isEqualTo(1);
		assertThat(scaled.getRGB(0, 0)).isEqualTo(0xff404040);
	}

	@Test
	void upscalesIntoTheRequestedDestination() {
		BufferedImage source = new BufferedImage(2, 1, BufferedImage.TYPE_INT_ARGB);
		source.setRGB(0, 0, 2, 1, new int[] { 0xffff0000, 0xff0000ff }, 0, 2);
		ScaleFilter filter = new ScaleFilter(4, 2);
		BufferedImage destination = filter.createCompatibleDestImage(source, null);
		assertThat(filter.filter(source, destination)).isSameAs(destination);
		assertThat(destination.getRGB(0, 1, 4, 1, null, 0, 4)).containsExactly(0xffff0000, 0xffff0000, 0xff0000ff, 0xff0000ff);
	}

}
