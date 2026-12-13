package name.modid.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import name.modid.client.mixin.GloamGraphicsAccessor;

/** Anti-aliased rounded rectangles using the signed-distance approach in EngineerClient's RoundedRectRenderer. */
final class GloamRoundedRect {
	private static final float AA_PADDING = 2.0f;
	private static final float FIXED_POINT_SCALE = 8.0f;
	private static final float RADIUS_SCALE = 4.0f;
	private static final VertexFormat FORMAT = VertexFormat.builder(0)
			.addAttribute(DefaultVertexFormat.POSITION_SEMANTIC_NAME, GpuFormat.RGB32_FLOAT)
			.addAttribute(DefaultVertexFormat.COLOR_SEMANTIC_NAME, GpuFormat.RGBA8_UNORM)
			.addAttribute(DefaultVertexFormat.UV0_SEMANTIC_NAME, GpuFormat.RG32_FLOAT)
			.addAttribute(DefaultVertexFormat.UV1_SEMANTIC_NAME, GpuFormat.RG16_SINT)
			.addAttribute(DefaultVertexFormat.UV2_SEMANTIC_NAME, GpuFormat.RG16_SINT)
			.addAttribute(DefaultVertexFormat.LINE_WIDTH_SEMANTIC_NAME, GpuFormat.R32_FLOAT)
			.build();
	private static final RenderPipeline PIPELINE = RenderPipelines.register(
			RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
					.withLocation(Identifier.fromNamespaceAndPath("gloam-client", "pipeline/rounded_rect"))
					.withFragmentShader(Identifier.fromNamespaceAndPath("gloam-client", "core/rounded_rect"))
					.withVertexShader(Identifier.fromNamespaceAndPath("gloam-client", "core/rounded_rect"))
					.withVertexBinding(0, FORMAT)
					.build()
	);
	private static Matrix3x2f cachedPose;

	private GloamRoundedRect() {}

	static void draw(GuiGraphicsExtractor graphics, int x, int y, int width, int height,
			int color, float topRadius, float bottomRadius) {
		if (width <= 0 || height <= 0 || (color >>> 24) == 0) return;
		float left = x;
		float top = y;
		float right = x + width;
		float bottom = y + height;
		float halfWidth = width * 0.5f;
		float halfHeight = height * 0.5f;
		float fullRadius = Math.min(halfWidth, halfHeight);
		int topRadii = packRadius(Math.min(topRadius, fullRadius))
				| (packRadius(Math.min(topRadius, fullRadius)) << 8);
		int bottomRadii = packRadius(Math.min(bottomRadius, fullRadius))
				| (packRadius(Math.min(bottomRadius, fullRadius)) << 8);

		Matrix3x2f pose = snapshotPose(graphics.pose());
		ScreenRectangle scissor = null;
		int quadX0 = (int) Math.floor(left - AA_PADDING);
		int quadY0 = (int) Math.floor(top - AA_PADDING);
		int quadX1 = (int) Math.ceil(right + AA_PADDING);
		int quadY1 = (int) Math.ceil(bottom + AA_PADDING);
		ScreenRectangle quad = new ScreenRectangle(quadX0, quadY0, quadX1 - quadX0, quadY1 - quadY0)
				.transformMaxBounds(pose);

		((GloamGraphicsAccessor) (Object) graphics).gloam$getGuiRenderState().addGuiElement(new RoundedRectElement(
				pose, quadX0, quadY0, quadX1, quadY1, (left + right) * 0.5f, (top + bottom) * 0.5f,
				color, fixedPoint(halfWidth), fixedPoint(halfHeight), topRadii, bottomRadii, scissor, quad));
	}

	private static Matrix3x2f snapshotPose(Matrix3x2fc current) {
		if (cachedPose != null && cachedPose.equals(current, 0.0f)) return cachedPose;
		cachedPose = new Matrix3x2f(current);
		return cachedPose;
	}

	private static int fixedPoint(float value) {
		return Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round(value * FIXED_POINT_SCALE)));
	}

	private static int packRadius(float radius) {
		return Math.max(0, Math.min(254, Math.round(radius * RADIUS_SCALE)));
	}

	private record RoundedRectElement(Matrix3x2fc pose, float x0, float y0, float x1, float y1,
			float centerX, float centerY, int color, int halfWidth, int halfHeight,
			int topRadii, int bottomRadii, ScreenRectangle scissor, ScreenRectangle bounds)
			implements GuiElementRenderState {
		@Override public RenderPipeline pipeline() { return PIPELINE; }
		@Override public TextureSetup textureSetup() { return TextureSetup.noTexture(); }
		@Override public ScreenRectangle scissorArea() { return scissor; }
		@Override public ScreenRectangle bounds() { return bounds; }

		@Override
		public void buildVertices(VertexConsumer consumer) {
			vertex(consumer, x0, y0);
			vertex(consumer, x0, y1);
			vertex(consumer, x1, y1);
			vertex(consumer, x1, y0);
		}

		private void vertex(VertexConsumer consumer, float x, float y) {
			consumer.addVertexWith2DPose(pose, x, y)
					.setColor(color)
					.setUv(x - centerX, y - centerY)
					.setUv1(halfWidth, halfHeight)
					.setUv2(topRadii, bottomRadii)
					.setLineWidth(0.0f);
		}
	}
}
