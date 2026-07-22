package com.misharo.common.entity;

import com.misharo.MiSharoMod;
import com.misharo.common.combat.CombatStyle;
import com.misharo.common.config.MiSharoConfig;
import com.misharo.common.entity.ai.MiSharoAutoPickupGoal;
import com.misharo.common.entity.ai.MiSharoAutoTorchGoal;
import com.misharo.common.entity.ai.MiSharoFollowOwnerGoal;
import com.misharo.common.entity.ai.MiSharoMiningGoal;
import com.misharo.common.entity.ai.MiSharoSurvivalGoal;
import com.misharo.common.leveling.LevelCurve;
import com.misharo.common.leveling.MiSharoRank;
import com.misharo.common.leveling.MiSharoTier;
import com.misharo.common.memory.MemoryBank;
import com.misharo.common.memory.MemoryType;
import com.misharo.common.personality.Personality;
import com.misharo.common.stats.SkillManager;
import com.misharo.common.stats.SkillType;
import com.misharo.common.tasks.TaskManager;
import com.misharo.common.tasks.TaskType;
import com.misharo.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;

/**
 * Mi-Sharo — the living companion entity.
 *
 * <p>An Artificial Spirit bound to a single owner. It carries its own stats (health, energy, hunger,
 * mood, loyalty), level &amp; XP, skill tree, personality, combat style, an inventory, a task queue,
 * and a world memory. Client-visible values are synched; everything else is persisted via NBT
 * (Chapter 12 — نظام الحفظ).</p>
 */
public class MiSharoEntity extends TamableAnimal implements MenuProvider {

    // ----- Synched (client-visible) data -----
    private static final EntityDataAccessor<Integer> DATA_LEVEL =
            SynchedEntityData.defineId(MiSharoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_XP =
            SynchedEntityData.defineId(MiSharoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ENERGY =
            SynchedEntityData.defineId(MiSharoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_HUNGER =
            SynchedEntityData.defineId(MiSharoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_MOOD =
            SynchedEntityData.defineId(MiSharoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_LOYALTY =
            SynchedEntityData.defineId(MiSharoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_TASK =
            SynchedEntityData.defineId(MiSharoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_PERSONALITY =
            SynchedEntityData.defineId(MiSharoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_COMBAT_STYLE =
            SynchedEntityData.defineId(MiSharoEntity.class, EntityDataSerializers.INT);

    public static final int MAX_STAT = 100;
    private static final int INVENTORY_SIZE = 27;

    // ----- Persisted (server-side) systems -----
    private final SimpleContainer inventory = new SimpleContainer(INVENTORY_SIZE);
    private final SkillManager skills = new SkillManager();
    private final MemoryBank memory = new MemoryBank();
    private final TaskManager tasks = new TaskManager();

    // lifetime statistics (Chapter 7 — تقرير الموارد)
    private long blocksMined;
    private long blocksPlaced;
    private long monstersDefeated;
    private long distanceTravelled;

    public MiSharoEntity(EntityType<? extends MiSharoEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    // ------------------------------------------------------------------
    // Attributes
    // ------------------------------------------------------------------
    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
    }

    // ------------------------------------------------------------------
    // Synched data
    // ------------------------------------------------------------------
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_LEVEL, 1);
        this.entityData.define(DATA_XP, 0);
        this.entityData.define(DATA_ENERGY, MAX_STAT);
        this.entityData.define(DATA_HUNGER, MAX_STAT);
        this.entityData.define(DATA_MOOD, 80);
        this.entityData.define(DATA_LOYALTY, 50);
        this.entityData.define(DATA_TASK, TaskType.FOLLOW.ordinal());
        this.entityData.define(DATA_PERSONALITY, Personality.CALM.ordinal());
        this.entityData.define(DATA_COMBAT_STYLE, CombatStyle.BALANCED.ordinal());
    }

    // ------------------------------------------------------------------
    // Goals (five-layer AI — Chapter 4)
    // ------------------------------------------------------------------
    @Override
    protected void registerGoals() {
        // Layer 1 — Survival
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MiSharoSurvivalGoal(this));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));

        // Layer 2 — Owner protection / current combat task
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2D, true));

        // Layer 3 — Current work task
        this.goalSelector.addGoal(5, new MiSharoMiningGoal(this));

        // Movement / follow
        this.goalSelector.addGoal(6, new MiSharoFollowOwnerGoal(this, 1.15D));

        // Layer 4 — Automatic chores
        this.goalSelector.addGoal(7, new MiSharoAutoPickupGoal(this));
        this.goalSelector.addGoal(8, new MiSharoAutoTorchGoal(this));

        // Layer 5 — Natural idle movement
        this.goalSelector.addGoal(9, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(11, new RandomLookAroundGoal(this));

        // Targeting
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                this::shouldAutoTargetMonsters));
    }

    private boolean shouldAutoTargetMonsters(LivingEntity candidate) {
        if (!(candidate instanceof Enemy) || candidate instanceof net.minecraft.world.entity.monster.Creeper) {
            // Creepers are handled defensively rather than charged head-on.
            return getCombatStyle() == CombatStyle.AGGRESSIVE && candidate instanceof Enemy;
        }
        CombatStyle style = getCombatStyle();
        if (style == CombatStyle.PASSIVE) {
            return false;
        }
        if (getCurrentTask() == TaskType.HUNT_MONSTERS || getCurrentTask() == TaskType.GUARD_AREA) {
            return true;
        }
        return style == CombatStyle.AGGRESSIVE;
    }

    // ------------------------------------------------------------------
    // Tick — stat drain, XP application, tier upkeep (Chapter 4 & 12)
    // ------------------------------------------------------------------
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            spawnAmbientParticles();
            return;
        }
        serverTick();
    }

    private void serverTick() {
        MiSharoConfig.Common cfg = MiSharoConfig.COMMON;

        // Hunger drain
        if (tickCount % cfg.hungerDrainTicks.get() == 0) {
            setHunger(getHunger() - 1);
        }
        // Energy: drain while working, recover while idle / sitting
        if (tickCount % cfg.energyDrainTicks.get() == 0) {
            boolean working = getCurrentTask() != TaskType.FOLLOW && getCurrentTask() != TaskType.IDLE && !isOrderedToSit();
            setEnergy(getEnergy() + (working ? -1 : (isOrderedToSit() ? 2 : 1)));
        }
        // Starvation lowers mood and slowly hurts
        if (getHunger() <= 0) {
            if (tickCount % 100 == 0) {
                setMood(getMood() - 1);
                this.hurt(this.damageSources().starve(), 1.0F);
            }
        }
        // Passive regen when well fed and calm
        if (getHunger() > 60 && getMood() > 40 && tickCount % 60 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.heal(1.0F);
        }

        // Periodic activity log / auto-save heartbeat
        if (tickCount % cfg.autoSaveIntervalTicks.get() == 0) {
            MiSharoMod.LOGGER.debug("Mi-Sharo {} heartbeat: lvl {} task {} hp {}/{}",
                    getUUID(), getLevel(), getCurrentTask(), (int) getHealth(), (int) getMaxHealth());
        }
    }

    private void spawnAmbientParticles() {
        if (this.random.nextInt(8) == 0) {
            double dx = this.getX() + (this.random.nextDouble() - 0.5D) * this.getBbWidth();
            double dy = this.getY() + this.random.nextDouble() * this.getBbHeight();
            double dz = this.getZ() + (this.random.nextDouble() - 0.5D) * this.getBbWidth();
            this.level().addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD, dx, dy, dz, 0, 0.01D, 0);
        }
    }

    // ------------------------------------------------------------------
    // Interaction
    // ------------------------------------------------------------------
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);

        if (!this.isTame() || !this.isOwnedBy(player)) {
            // Only the owner may interact (Chapter 12 — نظام الملكية).
            if (MiSharoConfig.COMMON.ownerOnlyCommands.get()) {
                return InteractionResult.PASS;
            }
        }

        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }

        // Feed a Treat: raises mood/loyalty/energy.
        if (held.is(ModItems.TREAT.get())) {
            feedTreat();
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            return InteractionResult.CONSUME;
        }

        // Upgrade Kit: +1 level.
        if (held.is(ModItems.UPGRADE_KIT.get())) {
            if (getLevel() < MiSharoConfig.COMMON.maxLevel.get()) {
                addLevels(1);
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
            }
            return InteractionResult.CONSUME;
        }

        // Sneak + interact: toggle sit.
        if (player.isSecondaryUseActive()) {
            this.setOrderedToSit(!this.isOrderedToSit());
            this.jumping = false;
            this.navigation.stop();
            this.setTarget(null);
            return InteractionResult.SUCCESS;
        }

        // Otherwise open the companion GUI.
        if (player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, this, buf -> buf.writeInt(this.getId()));
        }
        return InteractionResult.SUCCESS;
    }

    private void feedTreat() {
        setMood(getMood() + 20);
        setLoyalty(getLoyalty() + 10);
        setEnergy(getEnergy() + 25);
        this.heal(4.0F);
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.HEART,
                    getX(), getY() + getBbHeight(), getZ(), 5, 0.3D, 0.3D, 0.3D, 0.02D);
        }
    }

    // ------------------------------------------------------------------
    // Stat accessors
    // ------------------------------------------------------------------
    public int getLevel() {
        return this.entityData.get(DATA_LEVEL);
    }

    public void setLevel(int level) {
        int clamped = Math.max(1, Math.min(LevelCurve.MAX_LEVEL, level));
        this.entityData.set(DATA_LEVEL, clamped);
        applyLevelScaling();
    }

    public int getXp() {
        return this.entityData.get(DATA_XP);
    }

    public void setXp(int xp) {
        this.entityData.set(DATA_XP, Math.max(0, xp));
    }

    /** Grants XP and handles level-ups, tier changes and skill points (Chapter 8). */
    public void addXp(int amount) {
        if (amount <= 0 || getLevel() >= MiSharoConfig.COMMON.maxLevel.get()) {
            return;
        }
        int xp = getXp() + amount;
        int level = getLevel();
        while (level < MiSharoConfig.COMMON.maxLevel.get() && xp >= LevelCurve.xpToNext(level)) {
            xp -= LevelCurve.xpToNext(level);
            level++;
            onLevelUp(level);
        }
        setXp(xp);
        setLevel(level);
    }

    public void addLevels(int amount) {
        for (int i = 0; i < amount; i++) {
            if (getLevel() >= MiSharoConfig.COMMON.maxLevel.get()) {
                break;
            }
            setLevel(getLevel() + 1);
            onLevelUp(getLevel());
        }
        setXp(0);
    }

    private void onLevelUp(int newLevel) {
        skills.grantPoints(1);
        setMood(getMood() + 5);
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.TOTEM_OF_UNDYING,
                    getX(), getY() + getBbHeight() * 0.5D, getZ(), 20, 0.4D, 0.6D, 0.4D, 0.1D);
        }
        this.playSound(com.misharo.registry.ModSounds.LEVEL_UP.get(), 0.8F, 1.0F);
    }

    private void applyLevelScaling() {
        int level = getLevel();
        double maxHealth = 20.0D + level * 0.8D;
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
        this.getAttribute(Attributes.ATTACK_DAMAGE)
                .setBaseValue((3.0D + level * 0.15D) * MiSharoConfig.COMMON.combatDamageMultiplier.get());
        this.getAttribute(Attributes.ARMOR).setBaseValue(2.0D + level * 0.1D);
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.3D + Math.min(0.1D, level * 0.001D));
    }

    public int getEnergy() {
        return this.entityData.get(DATA_ENERGY);
    }

    public void setEnergy(int value) {
        this.entityData.set(DATA_ENERGY, clampStat(value));
    }

    public int getHunger() {
        return this.entityData.get(DATA_HUNGER);
    }

    public void setHunger(int value) {
        this.entityData.set(DATA_HUNGER, clampStat(value));
    }

    public int getMood() {
        return this.entityData.get(DATA_MOOD);
    }

    public void setMood(int value) {
        this.entityData.set(DATA_MOOD, clampStat(value));
    }

    public int getLoyalty() {
        return this.entityData.get(DATA_LOYALTY);
    }

    public void setLoyalty(int value) {
        this.entityData.set(DATA_LOYALTY, clampStat(value));
    }

    private static int clampStat(int value) {
        return Math.max(0, Math.min(MAX_STAT, value));
    }

    public TaskType getCurrentTask() {
        return TaskType.byIndex(this.entityData.get(DATA_TASK));
    }

    public void setCurrentTask(TaskType task) {
        this.entityData.set(DATA_TASK, task.ordinal());
        this.tasks.setCurrent(task);
        if (task != TaskType.STAY) {
            this.setOrderedToSit(false);
        }
    }

    public Personality getPersonality() {
        return Personality.byIndex(this.entityData.get(DATA_PERSONALITY));
    }

    public void setPersonality(Personality personality) {
        this.entityData.set(DATA_PERSONALITY, personality.ordinal());
    }

    public CombatStyle getCombatStyle() {
        return CombatStyle.values()[this.entityData.get(DATA_COMBAT_STYLE)];
    }

    public void setCombatStyle(CombatStyle style) {
        this.entityData.set(DATA_COMBAT_STYLE, style.ordinal());
    }

    public MiSharoTier getTier() {
        return MiSharoTier.forLevel(getLevel());
    }

    public MiSharoRank getRank() {
        return MiSharoRank.forLevel(getLevel());
    }

    public int getXpToNext() {
        return LevelCurve.xpToNext(getLevel());
    }

    // ----- System accessors -----
    public SimpleContainer getInventory() {
        return inventory;
    }

    public SkillManager getSkills() {
        return skills;
    }

    public MemoryBank getMemory() {
        return memory;
    }

    public TaskManager getTasks() {
        return tasks;
    }

    public long getBlocksMined() {
        return blocksMined;
    }

    public void recordBlockMined() {
        blocksMined++;
        addXp(1);
        skills.addExperience(SkillType.MINING, 1);
    }

    public void recordBlockPlaced() {
        blocksPlaced++;
        skills.addExperience(SkillType.BUILDING, 1);
    }

    public long getBlocksPlaced() {
        return blocksPlaced;
    }

    public long getMonstersDefeated() {
        return monstersDefeated;
    }

    public long getDistanceTravelled() {
        return distanceTravelled;
    }

    // ------------------------------------------------------------------
    // Combat hooks
    // ------------------------------------------------------------------
    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt && target instanceof LivingEntity living && !living.isAlive()) {
            monstersDefeated++;
            addXp(8);
            skills.addExperience(SkillType.COMBAT, 2);
        }
        return hurt;
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        // Never damage the owner; owner cannot damage Mi-Sharo either.
        if (source.getEntity() != null && source.getEntity().equals(this.getOwner())) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    // ------------------------------------------------------------------
    // MenuProvider (GUI)
    // ------------------------------------------------------------------
    @Override
    public Component getDisplayName() {
        return this.hasCustomName() ? this.getCustomName() : Component.translatable("entity.misharo.misharo");
    }

    @Nullable
    @Override
    public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int windowId,
            net.minecraft.world.entity.player.Inventory playerInventory, Player player) {
        return new com.misharo.common.inventory.MiSharoMenu(windowId, playerInventory, this);
    }

    // ------------------------------------------------------------------
    // Persistence (NBT — Chapter 12)
    // ------------------------------------------------------------------
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Level", getLevel());
        tag.putInt("Xp", getXp());
        tag.putInt("Energy", getEnergy());
        tag.putInt("Hunger", getHunger());
        tag.putInt("Mood", getMood());
        tag.putInt("Loyalty", getLoyalty());
        tag.putInt("Task", getCurrentTask().ordinal());
        tag.putInt("Personality", getPersonality().ordinal());
        tag.putInt("CombatStyle", getCombatStyle().ordinal());

        tag.putLong("BlocksMined", blocksMined);
        tag.putLong("BlocksPlaced", blocksPlaced);
        tag.putLong("MonstersDefeated", monstersDefeated);
        tag.putLong("DistanceTravelled", distanceTravelled);

        tag.put("Skills", skills.save());
        tag.put("Memory", memory.save());
        tag.put("Tasks", tasks.save());
        tag.put("Inventory", saveInventory());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setLevel(tag.getInt("Level"));
        setXp(tag.getInt("Xp"));
        setEnergy(tag.getInt("Energy"));
        setHunger(tag.getInt("Hunger"));
        setMood(tag.getInt("Mood"));
        setLoyalty(tag.getInt("Loyalty"));
        setCurrentTask(TaskType.byIndex(tag.getInt("Task")));
        setPersonality(Personality.byIndex(tag.getInt("Personality")));
        setCombatStyle(CombatStyle.values()[Math.floorMod(tag.getInt("CombatStyle"), CombatStyle.values().length)]);

        blocksMined = tag.getLong("BlocksMined");
        blocksPlaced = tag.getLong("BlocksPlaced");
        monstersDefeated = tag.getLong("MonstersDefeated");
        distanceTravelled = tag.getLong("DistanceTravelled");

        skills.load(tag.getCompound("Skills"));
        memory.load(tag.getList("Memory", Tag.TAG_COMPOUND));
        tasks.load(tag.getCompound("Tasks"));
        loadInventory(tag.getList("Inventory", Tag.TAG_COMPOUND));
    }

    private net.minecraft.nbt.ListTag saveInventory() {
        net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty()) {
                CompoundTag slot = new CompoundTag();
                slot.putByte("Slot", (byte) i);
                stack.save(slot);
                list.add(slot);
            }
        }
        return list;
    }

    private void loadInventory(net.minecraft.nbt.ListTag list) {
        inventory.clearContent();
        for (int i = 0; i < list.size(); i++) {
            CompoundTag slot = list.getCompound(i);
            int index = slot.getByte("Slot") & 255;
            if (index < inventory.getContainerSize()) {
                inventory.setItem(index, ItemStack.of(slot));
            }
        }
    }

    // ------------------------------------------------------------------
    // Sounds
    // ------------------------------------------------------------------
    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return com.misharo.registry.ModSounds.AMBIENT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return com.misharo.registry.ModSounds.HURT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return com.misharo.registry.ModSounds.DEATH.get();
    }

    // ------------------------------------------------------------------
    // Misc overrides
    // ------------------------------------------------------------------
    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        // Drop the inventory on death; the owner can retrieve items / revive with a Revival Crystal.
        if (!this.level().isClientSide) {
            this.memory.setUnique(MemoryType.DEATH, this.blockPosition(), dimensionKey());
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.isEmpty()) {
                    this.spawnAtLocation(stack);
                }
            }
            inventory.clearContent();
        }
        super.die(source);
    }

    public String dimensionKey() {
        return this.level().dimension().location().toString();
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        return null; // Mi-Sharo cannot breed — it is summoned.
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return this.isOwnedBy(player);
    }

    @Override
    protected void dropAllDeathLoot(net.minecraft.world.damagesource.DamageSource source) {
        // Inventory drop handled in die(); no vanilla mob loot.
    }

    /** Owner-facing convenience: whether this instance may accept commands from the given player. */
    public boolean canBeCommandedBy(Player player) {
        if (!MiSharoConfig.COMMON.ownerOnlyCommands.get()) {
            return true;
        }
        return this.isTame() && this.isOwnedBy(player);
    }
}
