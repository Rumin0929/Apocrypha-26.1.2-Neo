package com.rumin.apocrypha.client;

import com.rumin.apocrypha.Apocrypha;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class EchoSpiderRenderer extends SpiderRenderer {
    public EchoSpiderRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Apocrypha.MOD_ID, "textures/entity/echo_spider.png");

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return TEXTURE;
    }
}
