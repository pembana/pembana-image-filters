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

import com.jhlabs.image.CropFilter;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class CropFilterTests {

	@Test
	void cropsOnlyTheRequestedRectangleIntoACompatibleDestination() {
		BufferedImage source = new BufferedImage(4, 2, BufferedImage.TYPE_INT_ARGB);
		source.setRGB(2, 1, 0xff336699);
		CropFilter filter = new CropFilter(2, 1, 1, 1);
		BufferedImage destination = filter.createCompatibleDestImage(source, null);
		assertThat(filter.getBounds2D(source)).isEqualTo(new Rectangle(0, 0, 1, 1));
		assertThat(destination.getWidth()).isEqualTo(1);
		assertThat(destination.getHeight()).isEqualTo(1);
		assertThat(filter.filter(source, destination).getRGB(0, 0)).isEqualTo(0xff336699);
		assertThatIllegalArgumentException().isThrownBy(() -> filter.filter(source, source));
	}

	@Test
	void replacesTransparentPixelsAndClearsPaddingInReusedDestination() {
		BufferedImage source = new BufferedImage(2, 1, BufferedImage.TYPE_INT_ARGB);
		source.setRGB(1, 0, 0xff123456);
		BufferedImage destination = new BufferedImage(3, 1, BufferedImage.TYPE_INT_ARGB);
		destination.setRGB(0, 0, 3, 1, new int[] { -1, -1, -1 }, 0, 3);
		assertThat(new CropFilter(-1, 0, 3, 1).filter(source, destination)).isSameAs(destination);
		assertThat(destination.getRGB(0, 0, 3, 1, null, 0, 3)).containsExactly(0, 0, 0xff123456);
	}

	@Test
	void supportsOverlappingSourceAndDestinationRasters() {
		BufferedImage source = new BufferedImage(3, 1, BufferedImage.TYPE_INT_ARGB);
		source.setRGB(0, 0, 3, 1, new int[] { -1, 0xff112233, 0xff445566 }, 0, 3);
		BufferedImage destination = source.getSubimage(1, 0, 2, 1);
		new CropFilter(0, 0, 2, 1).filter(source, destination);
		assertThat(destination.getRGB(0, 0, 2, 1, null, 0, 2)).containsExactly(-1, 0xff112233);
	}

}
