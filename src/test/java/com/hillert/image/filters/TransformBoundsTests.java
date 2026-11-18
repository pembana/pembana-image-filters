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

import com.jhlabs.image.PerspectiveFilter;
import com.jhlabs.image.RotateFilter;
import com.jhlabs.image.WarpFilter;
import com.jhlabs.image.WarpGrid;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class TransformBoundsTests {

	private final BufferedImage source = new BufferedImage(8, 3, BufferedImage.TYPE_INT_ARGB);

	@Test
	void perspectiveUsesTheSameBoundsForEstimationAndAllocation() {
		PerspectiveFilter filter = new PerspectiveFilter(10, 20, 17, 20, 17, 24, 10, 24);
		assertThat(filter.getBounds2D(this.source)).isEqualTo(new Rectangle(10, 20, 7, 4));
		BufferedImage result = filter.filter(this.source, filter.createCompatibleDestImage(this.source, null));
		assertThat(result.getWidth()).isEqualTo(7);
		assertThat(result.getHeight()).isEqualTo(4);
	}

	@Test
	void rotationReportsTheExpandedRaster() {
		RotateFilter filter = new RotateFilter((float) (Math.PI / 4));
		Rectangle bounds = filter.getBounds2D(this.source).getBounds();
		BufferedImage result = filter.filter(this.source, null);
		assertThat(result.getWidth()).isEqualTo(bounds.width);
		assertThat(result.getHeight()).isEqualTo(bounds.height).isGreaterThan(this.source.getHeight());
	}

	@Test
	void rejectsUnrepresentableOutputBeforeAllocating() {
		PerspectiveFilter filter = new PerspectiveFilter(0, 0, 50000, 0, 50000, 50000, 0, 50000);
		assertThatIllegalArgumentException().isThrownBy(() -> filter.getBounds2D(this.source));
		assertThatIllegalArgumentException().isThrownBy(() -> filter.createCompatibleDestImage(this.source, null));
		assertThatIllegalArgumentException().isThrownBy(() -> filter.filter(this.source, this.source));
	}

	@Test
	void detectsOverflowInTheFrameStripWidth() {
		WarpFilter filter = new WarpFilter();
		filter.setFrames(1 << 30);
		assertThatExceptionOfType(ArithmeticException.class).isThrownBy(() -> filter.getBounds2D(this.source));
	}

	@Test
	void eachWarpedFrameOccupiesItsReportedPartOfTheStrip() {
		int width = this.source.getWidth();
		int height = this.source.getHeight();
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				this.source.setRGB(x, y, 0xff000000 | (x * 20 << 8) | y * 80);
			}
		}
		WarpGrid start = new WarpGrid(3, 3, width, height);
		WarpGrid end = new WarpGrid(3, 3, width, height);
		end.getXGrid()[4] = 2;
		WarpFilter filter = new WarpFilter(start, end);
		filter.setFrames(3);
		assertThat(filter.getBounds2D(this.source)).isEqualTo(new Rectangle(0, 0, width * 3, height));
		BufferedImage strip = filter.filter(this.source, null);
		for (int i = 0; i < 3; i++) {
			WarpGrid grid = new WarpGrid(3, 3, width, height);
			start.lerp(i / 2.0f, end, grid);
			BufferedImage frame = new WarpFilter(start, grid).filter(this.source, null);
			assertThat(strip.getRGB(i * width, 0, width, height, null, 0, width))
					.containsExactly(frame.getRGB(0, 0, width, height, null, 0, width));
		}
		assertThat(strip.getRGB(2, 1)).isNotEqualTo(strip.getRGB(2 * width + 2, 1));
	}

}
