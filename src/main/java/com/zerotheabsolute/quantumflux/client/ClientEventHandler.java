package com.zerotheabsolute.quantumflux.client;

import com.zerotheabsolute.quantumflux.QFConfig;
import com.zerotheabsolute.quantumflux.QuantumFlux;
import com.zerotheabsolute.quantumflux.blockentity.QuantumPylonBlockEntity;
import com.zerotheabsolute.quantumflux.init.QFBlockEntities;
import com.zerotheabsolute.quantumflux.init.QFItems;
import com.zerotheabsolute.quantumflux.client.renderer.PylonBlockEntityRenderer;
import com.zerotheabsolute.quantumflux.client.renderer.BeamRenderFrameBudget;
import com.zerotheabsolute.quantumflux.client.screen.GadgetScreen;
import com.zerotheabsolute.quantumflux.client.sound.PylonHumSoundInstance;
import com.zerotheabsolute.quantumflux.network.PylonSyncPayload;
import com.zerotheabsolute.quantumflux.util.BeamStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.PriorityQueue;

public final class ClientEventHandler implements net.fabricmc.api.ClientModInitializer {

    public ClientEventHandler() {}
    @Override public void onInitializeClient() {
        ModBusEvents.registerRenderers();
        ModBusEvents.onClientSetup();
        ModBusEvents.registerMenuScreens();
        ModBusEvents.registerBlockColors();
        ModBusEvents.registerItemColors();
        ClientNetworking.register();
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_WORLD_TICK.register(GameBusEvents::onClientLevelTick);
        net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.START.register(context -> { GameBusEvents.onRenderFrame(); PylonBlockEntityRenderer.setFrameFrustum(null); });
        net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_SETUP.register(context -> PylonBlockEntityRenderer.setFrameFrustum(context.frustum()));
        net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register((graphics, ticks) -> GameBusEvents.onRenderOverlay(graphics));
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> GameBusEvents.onLevelUnload());
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register((client, world) -> GameBusEvents.onLevelUnload());
    }


    // ── Renderer registration (MOD bus) ──

    public static class ModBusEvents {
        public static void registerRenderers() {
            net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(QFBlockEntities.QUANTUM_PYLON_BE.get(),
                    PylonBlockEntityRenderer::new);
        }

        public static void onClientSetup() {
                com.zerotheabsolute.quantumflux.network.ClientPayloadBridge.install(
                        ClientPacketHandlers::handlePylonSync,
                        ClientPacketHandlers::handlePylonTelemetry,
                        ClientPacketHandlers::handleNetworkListSync,
                        ClientPacketHandlers::handleNetworkTelemetry,
                        ClientPacketHandlers::handleActionResult);
                ClientScreenBridge.installGadgetScreenOpener(
                        pos -> Minecraft.getInstance().setScreen(pos == null ? new GadgetScreen() : new GadgetScreen(pos)));

                net.minecraft.client.renderer.item.ItemProperties.register(
                        QFItems.QUANTUM_GADGET.get(),
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(QuantumFlux.MODID, "reading"),
                        (stack, level, entity, seed) -> GameBusEvents.reading(stack, entity));
                net.minecraft.client.renderer.item.ItemProperties.register(
                        QFItems.QUANTUM_GADGET.get(),
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(QuantumFlux.MODID, "active"),
                        (stack, level, entity, seed) ->
                                Boolean.TRUE.equals(stack.get(
                                        com.zerotheabsolute.quantumflux.init.QFDataComponents.GADGET_ACTIVE.get()))
                                        ? 1.0f : 0.0f);
        }

        public static void registerMenuScreens() {
            net.minecraft.client.gui.screens.MenuScreens.register(com.zerotheabsolute.quantumflux.init.QFMenus.PYLON_UPGRADES.get(),
                    com.zerotheabsolute.quantumflux.client.screen.PylonUpgradeScreen::new);
        }

        public static void registerBlockColors() {
            net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.BLOCK.register((state, level, pos, tintIndex) -> {
                if (tintIndex != 0 || level == null || pos == null) return -1;
                // Top block reads from the bottom block's BE
                BlockPos bePos = state.getValue(com.zerotheabsolute.quantumflux.block.QuantumPylonBlock.HALF)
                        == com.zerotheabsolute.quantumflux.block.QuantumPylonBlock.PylonHalf.TOP
                        ? pos.below() : pos;
                if (level.getBlockEntity(bePos) instanceof QuantumPylonBlockEntity be) {
                    return be.getBeamColor();
                }
                return QFConfig.DEFAULT_BEAM_COLOR.get() & 0xFFFFFF;
            }, com.zerotheabsolute.quantumflux.init.QFBlocks.QUANTUM_PYLON.get());
        }

        public static void registerItemColors() {
            net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register((stack, tintIndex) -> {
                boolean active = Boolean.TRUE.equals(stack.get(
                        com.zerotheabsolute.quantumflux.init.QFDataComponents.GADGET_ACTIVE.get()));
                if (tintIndex == 1) return active ? 0xFF65E375 : 0xFF253E2D;
                if (tintIndex == 2) return active ? 0xFF512626 : 0xFFE25543;
                if (tintIndex != 0) return -1;
                if (!active) return 0xFF48565B;
                Integer color = stack.get(
                        com.zerotheabsolute.quantumflux.init.QFDataComponents.GADGET_COLOR.get());
                // Minecraft 1.21 item colors include alpha; a plain RGB value is invisible.
                return 0xFF000000 | (color == null ? QFConfig.DEFAULT_BEAM_COLOR.get() : color) & 0xFFFFFF;
            }, QFItems.QUANTUM_GADGET.get());
            net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register((stack, tintIndex) -> tintIndex == 0 ? 0xFF00CFE8 : -1,
                    QFItems.QUANTUM_PYLON.get());
        }
    }

    // ── Client tick + HUD overlay (GAME bus) ──

    public static class GameBusEvents {

        private static final Map<BlockPos, PylonHumSoundInstance> activeHums = new HashMap<>();
        private static final int MAX_CONCURRENT_HUMS = 3;
        private static final int PARTICLE_TICK_INTERVAL = 2;
        private static final int HUM_REFRESH_INTERVAL = 10;
        private static final int MAX_CACHE_ENTRIES_PER_EFFECT_TICK = 256;
        private static final int MAX_EFFECT_PYLONS_PER_TICK = 32;
        private static final int MAX_PARTICLES_PER_TICK = 64;
        private static final double HUM_START_DISTANCE_SQR = 6.0 * 6.0;
        private static final double HUM_STOP_DISTANCE_SQR = 8.0 * 8.0;

        public static void onRenderFrame() {
            BeamRenderFrameBudget.beginFrame();
            updateInspection();
        }

        public static void onClientLevelTick(net.minecraft.client.multiplayer.ClientLevel clientLevel) {
            if (clientLevel != Minecraft.getInstance().level) return;

            long gameTime = clientLevel.getGameTime();

            // Expire stale cache entries
            ClientDataCache.tick(gameTime);
            ClientNetworkCache.tick(gameTime);

            if (gameTime % PARTICLE_TICK_INTERVAL == 0) {
                spawnPylonParticles(clientLevel, gameTime);
            }

            if (gameTime % HUM_REFRESH_INTERVAL == 0) {
                managePylonHums(clientLevel);
            }
        }

        private static void spawnPylonParticles(
                net.minecraft.client.multiplayer.ClientLevel clientLevel, long gameTime) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null) return;

            int configuredPerPylon = QFConfig.MAX_PARTICLES_PER_PYLON.get();
            int renderDistance = QFConfig.MAX_BEAM_RENDER_DISTANCE.get();
            double maximumDistanceSqr = (double) renderDistance * renderDistance;
            Vec3 cameraPosition = minecraft.gameRenderer.getMainCamera().getPosition();
            int remainingParticles = MAX_PARTICLES_PER_TICK;
            int scannedEntries = 0;
            int processedPylons = 0;

            for (Map.Entry<BlockPos, ClientDataCache.PylonClientData> entry
                    : ClientDataCache.getAll().entrySet()) {
                if (++scannedEntries > MAX_CACHE_ENTRIES_PER_EFFECT_TICK
                        || processedPylons >= MAX_EFFECT_PYLONS_PER_TICK
                        || remainingParticles <= 0) {
                    break;
                }

                BlockPos pylonPos = entry.getKey();
                ClientDataCache.PylonClientData data = entry.getValue();
                if (!data.isPowered() || !clientLevel.hasChunkAt(pylonPos)
                        || cameraPosition.distanceToSqr(
                        pylonPos.getX() + 0.5,
                        pylonPos.getY() + 1.0,
                        pylonPos.getZ() + 0.5) > maximumDistanceSqr) {
                    continue;
                }

                processedPylons++;
                DustParticleOptions particle = createParticle(data.beamColor, 0.65f);

                if (data.outputEnabled && data.beamsVisible && data.beamStyle == BeamStyle.PARTICLE
                        && configuredPerPylon > 0 && data.connections != null
                        && !data.connections.isEmpty()) {
                    int particleCount = Math.min(configuredPerPylon,
                            Math.min(remainingParticles, data.connections.size()));
                    int firstConnection = clientLevel.random.nextInt(data.connections.size());

                    for (int index = 0; index < data.connections.size() && particleCount > 0; index++) {
                        PylonSyncPayload.ConnectionEntry connection = data.connections.get(
                                (firstConnection + index) % data.connections.size());
                        if (connection.status() != com.zerotheabsolute.quantumflux.util.ConnectionStatus.TRANSFERRING
                                || connection.lastTransferred() <= 0 || !clientLevel.hasChunkAt(connection.pos())
                                || !isConnectionInRange(pylonPos, connection.pos(), data.effectiveRange)) continue;

                        int slot = (firstConnection + index) % data.connections.size();
                        double speed = Math.max(0.1, Math.min(5.0, data.pulseSpeed)) * 0.20;
                        Vec3 position = data.beamEndpoints.particlePoint(clientLevel, pylonPos, connection.pos(),
                                slot, data.connections.size(), gameTime, speed);
                        clientLevel.addParticle(particle, position.x, position.y, position.z,
                                0.0, 0.0, 0.0);
                        particleCount--;
                        remainingParticles--;
                    }
                }

                // A sparse core sparkle replaces the old frame-rate-dependent renderer particles.
                if (gameTime % 6 == 0 && remainingParticles > 0) {
                    double x = pylonPos.getX() + 0.42 + clientLevel.random.nextDouble() * 0.16;
                    double y = pylonPos.getY() + 1.54 + clientLevel.random.nextDouble() * 0.16;
                    double z = pylonPos.getZ() + 0.42 + clientLevel.random.nextDouble() * 0.16;
                    clientLevel.addParticle(particle, x, y, z,
                            (clientLevel.random.nextDouble() - 0.5) * 0.008,
                            clientLevel.random.nextDouble() * 0.012,
                            (clientLevel.random.nextDouble() - 0.5) * 0.008);
                    remainingParticles--;
                }
            }
        }

        private static DustParticleOptions createParticle(int color, float scale) {
            return new DustParticleOptions(new Vector3f(
                    ((color >> 16) & 0xFF) / 255.0f,
                    ((color >> 8) & 0xFF) / 255.0f,
                    (color & 0xFF) / 255.0f), scale);
        }

        private static boolean isConnectionInRange(BlockPos source, BlockPos target, int effectiveRange) {
            long maximum = Math.max(8, Math.min(256, effectiveRange)) + 2L;
            long deltaX = (long) target.getX() - source.getX();
            long deltaY = (long) target.getY() - source.getY();
            long deltaZ = (long) target.getZ() - source.getZ();
            if (Math.abs(deltaX) > maximum || Math.abs(deltaY) > maximum || Math.abs(deltaZ) > maximum) {
                return false;
            }
            return deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ <= maximum * maximum;
        }

        private static void managePylonHums(net.minecraft.client.multiplayer.ClientLevel clientLevel) {
            var mc = Minecraft.getInstance();
            if (mc.player == null) return;
            var soundManager = mc.getSoundManager();

            // Remove stale hums using a wider stop radius to avoid boundary thrashing.
            Iterator<Map.Entry<BlockPos, PylonHumSoundInstance>> it = activeHums.entrySet().iterator();
            while (it.hasNext()) {
                var entry = it.next();
                PylonHumSoundInstance hum = entry.getValue();
                if (hum.isStopped() || !soundManager.isActive(hum)) {
                    it.remove();
                    continue;
                }
                ClientDataCache.PylonClientData data = ClientDataCache.get(entry.getKey());
                boolean tooFar = mc.player.blockPosition().distSqr(entry.getKey()) > HUM_STOP_DISTANCE_SQR;
                if (data == null || !data.isPowered() || tooFar || QFConfig.PYLON_HUM_VOLUME.get() <= 0
                        || !clientLevel.hasChunkAt(entry.getKey())) {
                    hum.requestFadeOut();
                } else {
                    hum.resume();
                    hum.setTransferring(data.outputEnabled && data.throughput > 0);
                }
            }

            int availableSlots = MAX_CONCURRENT_HUMS - activeHums.size();
            if (availableSlots <= 0 || QFConfig.PYLON_HUM_VOLUME.get() <= 0) return;

            PriorityQueue<HumCandidate> nearestCandidates = new PriorityQueue<>(
                    java.util.Comparator.comparingDouble(HumCandidate::distanceSqr).reversed());
            int scannedEntries = 0;
            for (Map.Entry<BlockPos, ClientDataCache.PylonClientData> entry
                    : ClientDataCache.getAll().entrySet()) {
                if (++scannedEntries > MAX_CACHE_ENTRIES_PER_EFFECT_TICK) break;
                BlockPos pos = entry.getKey();
                if (!entry.getValue().isPowered() || activeHums.containsKey(pos)
                        || !clientLevel.hasChunkAt(pos)) {
                    continue;
                }
                double distanceSqr = mc.player.blockPosition().distSqr(pos);
                if (distanceSqr > HUM_START_DISTANCE_SQR) continue;

                nearestCandidates.offer(new HumCandidate(pos, distanceSqr));
                if (nearestCandidates.size() > availableSlots) {
                    nearestCandidates.poll();
                }
            }

            var candidates = new java.util.ArrayList<>(nearestCandidates);
            candidates.sort(java.util.Comparator.comparingDouble(HumCandidate::distanceSqr));
            for (HumCandidate candidate : candidates) {
                BlockPos pos = candidate.pos();

                PylonHumSoundInstance hum = new PylonHumSoundInstance(pos);
                var data = ClientDataCache.get(pos);
                hum.setTransferring(data != null && data.outputEnabled && data.throughput > 0);
                soundManager.play(hum);
                activeHums.put(pos, hum);
            }
        }

        private record HumCandidate(BlockPos pos, double distanceSqr) {
        }

        public static void onLevelUnload() {
            {
                stopAllHums();
                ClientDataCache.clear();
                ClientNetworkCache.clear();
            }
        }

        private static void stopAllHums() {
            for (PylonHumSoundInstance sound : activeHums.values()) {
                Minecraft.getInstance().getSoundManager().stop(sound);
            }
            activeHums.clear();
        }

        public static void onRenderOverlay(GuiGraphics gfx) {
            Minecraft mc = Minecraft.getInstance();
            ItemStack held = activeGadget(mc);
            if (held.isEmpty()) return;
            Player player = mc.player;

            int messageY = PylonReadout.HUD_TOP;

            // Context-sensitive overlay based on what the player is looking at
            HitResult hit = mc.hitResult;
            Component overlayText = null;

            if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
                BlockPos target = blockHit.getBlockPos();
                Level level = player.level();

                BlockPos pylonPos = resolvePylonBottom(level, target);
                if (pylonPos != null) {
                    ClientDataCache.PylonClientData data = ClientDataCache.get(pylonPos);
                    if (data != null) {
                        messageY = PylonReadout.renderHud(gfx, mc, data);
                    } else {
                        overlayText = Component.translatable("overlay.quantumflux.pylon.no_data");
                    }
                } else {
                    var receiver = ClientDataCache.inspect(target);
                    if (receiver != null) messageY = PylonReadout.renderReceiver(gfx, mc, receiver);
                }
            }

            var linkData = held.get(com.zerotheabsolute.quantumflux.init.QFDataComponents.LINKING_DATA.get());
            if (linkData != null && linkData.active()) {
                Component linkMessage = Component.translatable("overlay.quantumflux.linking",
                        linkData.pylonPos().getX(), linkData.pylonPos().getY(), linkData.pylonPos().getZ());
                messageY = PylonReadout.renderHudMessage(gfx, mc, linkMessage, messageY, 0xFFFFFF00);
            }

            if (overlayText != null) {
                PylonReadout.renderHudMessage(gfx, mc, overlayText, messageY, 0xFF7FEFFF);
            }
        }

        private static ItemStack activeGadget(Minecraft mc) {
            if (mc.player == null || mc.screen != null || mc.options.hideGui
                    || !QFConfig.SHOW_GADGET_OVERLAY.get()) return ItemStack.EMPTY;
            ItemStack held = mc.player.getMainHandItem();
            if (!held.is(QFItems.QUANTUM_GADGET.get())) held = mc.player.getOffhandItem();
            return held.is(QFItems.QUANTUM_GADGET.get()) && Boolean.TRUE.equals(held.get(com.zerotheabsolute.quantumflux.init.QFDataComponents.GADGET_ACTIVE.get()))
                    ? held : ItemStack.EMPTY;
        }

        // Values are the reading thresholds used by the Gadget's item model.
        private enum Display {
            NETWORK, EMPTY, LOW, HALF, HIGH, FULL, FLOW, IDLE, PAUSED, CHECK;

            static Display charge(ClientDataCache.PylonClientData pylon) {
                if (pylon == null || pylon.maxEnergy <= 0) return NETWORK;
                if (pylon.energy <= 0) return EMPTY;
                if (pylon.energy >= pylon.maxEnergy) return FULL;
                long percent = 100L * pylon.energy / pylon.maxEnergy;
                return percent < 34 ? LOW : percent < 67 ? HALF : HIGH;
            }

            static Display input(ClientDataCache.Receiver receiver) {
                if (receiver.primary().delivering()) return FLOW;
                var status = receiver.primary().link().status();
                for (var input : receiver.inputs()) {
                    if (input.link().status() != status) return CHECK;
                }
                return switch (status) {
                    case FULL -> FULL;
                    case PAUSED -> PAUSED;
                    case WAITING -> IDLE;
                    default -> CHECK;
                };
            }
        }

        private static Display reading = Display.NETWORK;

        private static float reading(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
            if (reading == Display.NETWORK) return 0;
            Minecraft mc = Minecraft.getInstance();
            if (entity == null || entity != mc.player || stack != activeGadget(mc)) return 0;
            return reading.ordinal() / 16.0f;
        }

        private static void updateInspection() {
            Minecraft mc = Minecraft.getInstance();
            BlockPos source = null, receiver = null;
            reading = Display.NETWORK;
            if (mc.level != null && mc.hitResult instanceof BlockHitResult hit
                    && hit.getType() == HitResult.Type.BLOCK && !activeGadget(mc).isEmpty()) {
                BlockPos target = hit.getBlockPos();
                source = resolvePylonBottom(mc.level, target);
                if (source != null) {
                    reading = Display.charge(ClientDataCache.get(source));
                } else {
                    var inputs = ClientDataCache.inspect(target);
                    if (inputs != null) {
                        receiver = target;
                        reading = Display.input(inputs);
                    }
                }
            }
            BeamRenderFrameBudget.inspect(source, receiver);
        }

        private static BlockPos resolvePylonBottom(Level level, BlockPos target) {
            var state = level.getBlockState(target);
            if (!(state.getBlock() instanceof com.zerotheabsolute.quantumflux.block.QuantumPylonBlock)) {
                return null;
            }
            return state.getValue(com.zerotheabsolute.quantumflux.block.QuantumPylonBlock.HALF)
                    == com.zerotheabsolute.quantumflux.block.QuantumPylonBlock.PylonHalf.TOP
                    ? target.below()
                    : target;
        }
    }
}
