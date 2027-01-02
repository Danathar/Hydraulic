package org.geysermc.hydraulic.fabric.test.entity;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * A GeckoLib mob with no animations, whose arm and jaw are turned by angles the server works out each tick.
 */
public class Puppet extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<Float> DATA_ARM_ANGLE = SynchedEntityData.defineId(Puppet.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_JAW_ANGLE = SynchedEntityData.defineId(Puppet.class, EntityDataSerializers.FLOAT);
    private static final String ARM_SWING = "ArmSwing";
    private static final String JAW_OPEN = "JawOpen";
    private static final float DEFAULT_ARM_SWING = 45F;
    private static final float DEFAULT_JAW_OPEN = 25F;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private float armSwing = DEFAULT_ARM_SWING;
    private float jawOpen = DEFAULT_JAW_OPEN;

    public Puppet(EntityType<? extends Puppet> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ARM_ANGLE, 0F);
        builder.define(DATA_JAW_ANGLE, 0F);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.entityData.set(DATA_ARM_ANGLE, (float) Math.sin(this.tickCount * 0.1) * this.armSwing);
            this.entityData.set(DATA_JAW_ANGLE, (float) Math.abs(Math.sin(this.tickCount * 0.25)) * this.jawOpen);
        }
    }

    // Both can be changed with /data merge while the server runs
    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.armSwing = input.getFloatOr(ARM_SWING, DEFAULT_ARM_SWING);
        this.jawOpen = input.getFloatOr(JAW_OPEN, DEFAULT_JAW_OPEN);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putFloat(ARM_SWING, this.armSwing);
        output.putFloat(JAW_OPEN, this.jawOpen);
    }

    public float getArmAngle() {
        return this.entityData.get(DATA_ARM_ANGLE);
    }

    public float getJawAngle() {
        return this.entityData.get(DATA_JAW_ANGLE);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
