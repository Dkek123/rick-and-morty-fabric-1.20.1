package dev.dkk.rickmorty.world;

import dev.dkk.rickmorty.sound.ModSounds;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import java.util.List;

/** World-wide, opt-in multiverse incidents. One event occurs every 60 seconds. */
public final class ChaosEventManager {
    public static final String ENABLED_TAG = "rick_and_morty_chaos_enabled";
    private static long ticks;
    private ChaosEventManager() {}

    public static boolean toggle(PlayerEntity player) {
        if (player.getCommandTags().contains(ENABLED_TAG)) {
            player.getCommandTags().remove(ENABLED_TAG);
            return false;
        }
        player.addCommandTag(ENABLED_TAG);
        return true;
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(ChaosEventManager::tick);
    }

    private static void tick(MinecraftServer server) {
        ticks++;
        if (ticks % 1200L != 0L) return;
        List<ServerPlayerEntity> active = server.getPlayerManager().getPlayerList().stream()
                .filter(p -> p.getCommandTags().contains(ENABLED_TAG) && p.isAlive()).toList();
        if (active.isEmpty()) return;
        ServerPlayerEntity anchor = active.get(server.getOverworld().random.nextInt(active.size()));
        trigger(server, anchor);
    }

    private static void broadcast(MinecraftServer server, String message) {
        server.getPlayerManager().broadcast(Text.literal("§d[МУЛЬТИВСЕЛЕННАЯ] §f" + message), false);
    }

    private static void trigger(MinecraftServer server, ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        switch (w.random.nextInt(8)) {
            case 0 -> citadelRaid(server,p,w);
            case 1 -> cronenbergBreach(server,p,w);
            case 2 -> portalStorm(server,p,w);
            case 3 -> schwiftyBroadcast(server,p,w);
            case 4 -> pickleRickIncident(server,p,w);
            case 5 -> treasureDrop(server,p,w);
            case 6 -> patrikCabbage(server,p,w);
            default -> secretCache(server,p,w);
        }
    }

    private static void citadelRaid(MinecraftServer s, ServerPlayerEntity p, ServerWorld w) {
        broadcast(s,"Совет Риков засёк твою пушку. Отряд зачистки уже здесь!");
        w.playSound(null,p.getBlockPos(),ModSounds.RICK_OH_SHIT,SoundCategory.PLAYERS,1.0F,1.0F);
        spawnEnemy(p,EntityType.PILLAGER,"Охотник Совета Риков",32,1.25);
        spawnEnemy(p,EntityType.PILLAGER,"Охотник Совета Риков",32,1.25);
        spawnEnemy(p,EntityType.VINDICATOR,"Каратель Цитадели",48,1.35);
        spawnEnemy(p,EntityType.EVOKER,"Техник портальной полиции",36,1.05);
        p.sendMessage(Text.literal("§cЦель: переживи рейд и забери снаряжение охотников."),false);
    }

    private static void cronenbergBreach(MinecraftServer s,ServerPlayerEntity p,ServerWorld w) {
        broadcast(s,"Кроненбергская мутация прорвала карантин. Не подпускай их!");
        w.playSound(null,p.getBlockPos(),ModSounds.RICK_GOD_DAMN,SoundCategory.PLAYERS,0.9F,0.95F);
        for(int i=0;i<6;i++) spawnEnemy(p,EntityType.ZOMBIE,"Кроненберг-мутант",30,1.35);
        for(int i=0;i<2;i++) spawnEnemy(p,EntityType.SPIDER,"Мутировавший паук",26,1.45);
        p.sendMessage(Text.literal("§cЦель: уничтожь мутантов и собери их добычу."),false);
    }

    private static void portalStorm(MinecraftServer s,ServerPlayerEntity p,ServerWorld w) {
        broadcast(s,"ПОРТАЛЬНЫЙ ШТОРМ! Из разломов лезут существа из других измерений.");
        w.playSound(null,p.getBlockPos(),ModSounds.PORTAL_OPEN,SoundCategory.PLAYERS,1.0F,0.8F);
        for(int i=0;i<3;i++) spawnEnemy(p,EntityType.ENDERMAN,"Разломный странник",50,1.2);
        for(int i=0;i<2;i++) spawnEnemy(p,EntityType.WITCH,"Ведьма из соседней реальности",28,1.0);
        w.spawnParticles(ParticleTypes.PORTAL,p.getX(),p.getY()+1,p.getZ(),160,5,2,5,0.18);
        p.sendMessage(Text.literal("§5Цель: переживи волну пришельцев."),false);
    }

    private static void schwiftyBroadcast(MinecraftServer s,ServerPlayerEntity p,ServerWorld w) {
        broadcast(s,"СЕГОДНЯ ВСЕ ДОЛЖНЫ БЫТЬ ШВИФТИ! Даже криперы.");
        w.playSound(null,p.getBlockPos(),ModSounds.GET_SCHWIFTY,SoundCategory.RECORDS,1.0F,1.0F);
        w.spawnParticles(ParticleTypes.NOTE,p.getX(),p.getY()+1,p.getZ(),100,8,3,8,0);
        w.getEntitiesByClass(MobEntity.class,p.getBoundingBox().expand(32),MobEntity::isAlive)
                .forEach(m->m.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING,240,0)));
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED,400,1));
        p.sendMessage(Text.literal("§eСобытие: танцпол на 20 секунд. Не дай вечеринке закончиться!"),false);
    }

    private static void pickleRickIncident(MinecraftServer s,ServerPlayerEntity p,ServerWorld w) {
        broadcast(s,"ОГУРЧИК РИК ОБЪЯВИЛСЯ. Он очень зол и очень солёный.");
        w.playSound(null,p.getBlockPos(),ModSounds.PICKLE_RICK,SoundCategory.PLAYERS,1.0F,1.0F);
        spawnEnemy(p,EntityType.ZOMBIE,"ОГУРЧИК РИК",100,1.55);
        p.sendMessage(Text.literal("§cБОСС: Огурчик Рик. Не дай ему добраться до тебя!"),false);
    }

    private static void treasureDrop(MinecraftServer s,ServerPlayerEntity p,ServerWorld w) {
        broadcast(s,"Из соседней реальности сбросили контрабанду. Успей подобрать!");
        Item[] loot={Items.ENDER_PEARL,Items.AMETHYST_SHARD,Items.DIAMOND,Items.EMERALD,Items.GOLD_INGOT,Items.GLOWSTONE_DUST,Items.NETHERITE_SCRAP};
        for(int i=0;i<12;i++){
            ItemStack stack=new ItemStack(loot[w.random.nextInt(loot.length)],1+w.random.nextInt(2));
            Vec3d pos=p.getPos().add(w.random.nextDouble()*12-6,10,w.random.nextDouble()*12-6);
            net.minecraft.entity.ItemEntity item=new net.minecraft.entity.ItemEntity(w,pos.x,pos.y,pos.z,stack);
            item.setVelocity(w.random.nextDouble()*0.12-0.06,-0.25,w.random.nextDouble()*0.12-0.06);
            w.spawnEntity(item);
        }
        w.spawnParticles(ParticleTypes.END_ROD,p.getX(),p.getY()+8,p.getZ(),70,5,2,5,0.04);
        w.playSound(null,p.getBlockPos(),ModSounds.RICK_WUBBA,SoundCategory.PLAYERS,0.9F,1.0F);
    }

    private static void patrikCabbage(MinecraftServer s,ServerPlayerEntity p,ServerWorld w) {
        broadcast(s,"ПАТРИК-КАПУСТОЧКА! Это событие не должно было попасть в эту вселенную.");
        w.playSound(null,p.getBlockPos(),ModSounds.MEME_PATRIK,SoundCategory.RECORDS,0.95F,1.0F);
        for(int i=0;i<14;i++){
            ItemStack cabbage=new ItemStack(Items.SLIME_BALL);
            cabbage.setCustomName(Text.literal("§aПатрикова капусточка"));
            Vec3d pos=p.getPos().add(w.random.nextDouble()*18-9,8+w.random.nextDouble()*5,w.random.nextDouble()*18-9);
            net.minecraft.entity.ItemEntity item=new net.minecraft.entity.ItemEntity(w,pos.x,pos.y,pos.z,cabbage);
            item.setVelocity(0,-0.18,0); w.spawnEntity(item);
        }
        w.spawnParticles(ParticleTypes.HAPPY_VILLAGER,p.getX(),p.getY()+2,p.getZ(),90,8,3,8,0.06);
    }

    private static void secretCache(MinecraftServer s,ServerPlayerEntity p,ServerWorld w) {
        broadcast(s,"В эфире секретная передача. Где спрятан тайник? Не скажу.");
        w.playSound(null,p.getBlockPos(),ModSounds.MEME_NE_SAY,SoundCategory.PLAYERS,1.0F,1.0F);
        Item[] loot={Items.GOLDEN_APPLE,Items.DIAMOND,Items.ENDER_PEARL,Items.EXPERIENCE_BOTTLE};
        for(int i=0;i<4;i++){
            ItemStack stack=new ItemStack(loot[w.random.nextInt(loot.length)]);
            net.minecraft.entity.ItemEntity item=new net.minecraft.entity.ItemEntity(w,
                    p.getX()+w.random.nextDouble()*4-2,p.getY()+1,p.getZ()+w.random.nextDouble()*4-2,stack);
            w.spawnEntity(item);
        }
    }

    private static void spawnEnemy(ServerPlayerEntity owner, EntityType<? extends MobEntity> type,
                                   String name,double health,double speed) {
        ServerWorld world=owner.getServerWorld();
        MobEntity mob=type.create(world);
        if(mob==null)return;
        int dx=world.random.nextInt(13)-6, dz=world.random.nextInt(13)-6;
        BlockPos ground=world.getTopPosition(Heightmap.Type.MOTION_BLOCKING,owner.getBlockPos().add(dx,0,dz));
        mob.refreshPositionAndAngles(ground.getX()+0.5D,ground.getY(),ground.getZ()+0.5D,
                world.random.nextFloat()*360.0F,0.0F);
        mob.setCustomName(Text.literal(name)); mob.setCustomNameVisible(true); mob.setPersistent();
        if(mob.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH)!=null){
            mob.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(health);
            mob.setHealth((float)health);
        }
        if(mob.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED)!=null)
            mob.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(speed);
        mob.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING,400,0));
        world.spawnEntity(mob);
    }
}
