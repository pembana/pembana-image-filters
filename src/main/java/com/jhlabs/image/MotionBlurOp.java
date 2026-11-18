/*
 * MIT License
 *
 * Copyright (c) 2025 Jerry Huxtable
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
package com.jhlabs.image;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

/**
 * The MotionBlurOp class applies a motion blur effect to a given image.
 * The blur effect is adjustable based on parameters such as distance, angle, rotation,
 * zoom, and center of transformation.
 * <p>
 * This class extends {@link AbstractBufferedImageOp} and overrides the filter method to
 * implement the motion blur effect using a series of transformations.
 *
 * @author Jerry Huxtable
 * @author Gunnar Hillert
 */
public class MotionBlurOp extends AbstractBufferedImageOp {
	private float centreX = 0.5f;
	private float centreY = 0.5f;
	private float distance;
	private float angle;
	private float rotation;
	private float zoom;

	public MotionBlurOp() {
	}

	public MotionBlurOp(float distance, float angle, float rotation, float zoom) {
		this.distance = distance;
		this.angle = angle;
		this.rotation = rotation;
		this.zoom = zoom;
	}

	public void setAngle(float angle) {
		this.angle = angle;
	}

	public float getAngle() {
		return this.angle;
	}

	public void setDistance(float distance) {
		this.distance = distance;
	}

	public float getDistance() {
		return this.distance;
	}

	public void setRotation(float rotation) {
		this.rotation = rotation;
	}

	public float getRotation() {
		return this.rotation;
	}

	public void setZoom(float zoom) {
		this.zoom = zoom;
	}

	public float getZoom() {
		return this.zoom;
	}

	public void setCentreX(float centreX) {
		this.centreX = centreX;
	}

	public float getCentreX() {
		return this.centreX;
	}

	public void setCentreY(float centreY) {
		this.centreY = centreY;
	}

	public float getCentreY() {
		return this.centreY;
	}

	public void setCentre(Point2D centre) {
		this.centreX = (float) centre.getX();
		this.centreY = (float) centre.getY();
	}

	public Point2D getCentre() {
		return new Point2D.Float(this.centreX, this.centreY);
	}

	@Override
	public BufferedImage filter(BufferedImage src, BufferedImage dst) {
		float cx = (float) src.getWidth() * this.centreX;
		float cy = (float) src.getHeight() * this.centreY;
		float imageRadius = (float) Math.hypot(cx, cy);
		float maxDistance = this.distance + Math.abs(this.rotation * imageRadius) + this.zoom * imageRadius;
		if (!Float.isFinite(maxDistance) || !Float.isFinite(this.angle)) {
			throw new IllegalArgumentException("Motion blur distance and angle must be finite");
		}
		if (dst == null) {
			dst = createCompatibleDestImage(src, null);
		}
		int distancePixels = (int) maxDistance;
		if (distancePixels <= 1) {
			Graphics2D g = dst.createGraphics();
			g.drawRenderedImage(src, null);
			g.dispose();
			return dst;
		}

		int steps = Integer.SIZE - Integer.numberOfLeadingZeros(distancePixels - 1);
		float translateX = (float) (this.distance * Math.cos(this.angle)) / maxDistance;
		float translateY = (float) (this.distance * -Math.sin(this.angle)) / maxDistance;
		float scale = this.zoom / maxDistance;
		float rotate = this.rotation / maxDistance;
		BufferedImage tsrc = src;
		BufferedImage tmp = createCompatibleDestImage(src, null);
		for (int i = 0; i < steps; i++) {
			Graphics2D g = tmp.createGraphics();
			g.drawImage(tsrc, null, null);
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));

			g.translate(cx + translateX, cy + translateY);
			g.scale(1.0001 + scale, 1.0001 + scale);  // The .0001 works round a bug on Windows where drawImage throws an ArrayIndexOutofBoundException
			if (this.rotation != 0) {
				g.rotate(rotate);
			}
			g.translate(-cx, -cy);

			g.drawImage(dst, null, null);
			g.dispose();
			BufferedImage ti = dst;
			dst = tmp;
			tmp = ti;
			tsrc = dst;

			translateX *= 2;
			translateY *= 2;
			scale *= 2;
			rotate *= 2;
		}
		return dst;
	}

	@Override
	public String toString() {
		return "Blur/Motion Blur...";
	}
}
