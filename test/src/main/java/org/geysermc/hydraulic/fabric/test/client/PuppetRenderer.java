package org.geysermc.hydraulic.fabric.test.client;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import org.geysermc.hydraulic.fabric.test.ModEntities;
import org.geysermc.hydraulic.fabric.test.entity.Puppet;

/**
 * Turns the puppet's bones itself, from what the entity holds, instead of playing an animation.
 */
public class PuppetRenderer<R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<Puppet, R> {
    private static final DataTicket<Float> ARM_ANGLE = DataTicket.create("hydraulic_test_mod_arm_angle", Float.class);
    private static final DataTicket<Float> JAW_ANGLE = DataTicket.create("hydraulic_test_mod_jaw_angle", Float.class);

    public PuppetRenderer(EntityRendererProvider.Context context) {
        super(context, ModEntities.PUPPET);
    }

    @Override
    public void addRenderData(Puppet puppet, Void relatedObject, R state, float partialTick) {
        state.addGeckolibData(ARM_ANGLE, puppet.getArmAngle());
        state.addGeckolibData(JAW_ANGLE, puppet.getJawAngle());
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
        float arm = renderPassInfo.getOrDefaultGeckolibData(ARM_ANGLE, 0F) * Mth.DEG_TO_RAD;
        float jaw = -renderPassInfo.getOrDefaultGeckolibData(JAW_ANGLE, 0F) * Mth.DEG_TO_RAD;
        snapshots.ifPresent("arm", bone -> bone.setRotX(arm));
        snapshots.ifPresent("jaw", bone -> bone.setRotX(jaw));
    }
}
