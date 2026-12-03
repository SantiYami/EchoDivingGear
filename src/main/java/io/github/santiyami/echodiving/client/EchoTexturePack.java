package io.github.santiyami.echodiving.client;

import io.github.santiyami.echodiving.EchoDiving;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Optional;
import java.util.Set;

/**
 * A resource pack that lives in memory and serves the textures built by {@link EchoTextures}.
 * It sits at the bottom of the pack list, so resource packs can still retexture the Echo gear.
 */
public final class EchoTexturePack extends AbstractPackResources {
    private static final String ID = EchoDiving.MOD_ID + "_textures";
    private static final Component TITLE = Component.literal("Echo Diving Gear textures");
    private static final PackMetadataSection META = new PackMetadataSection(
            Component.literal("Echo textures built from Create's netherite diving gear"),
            SharedConstants.getCurrentVersion().getPackVersion(PackType.CLIENT_RESOURCES), Optional.empty());

    private EchoTexturePack(PackLocationInfo location) {
        super(location);
    }

    public static void register(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }
        PackLocationInfo location = new PackLocationInfo(ID, TITLE, PackSource.BUILT_IN, Optional.empty());
        Pack pack = Pack.readMetaAndCreate(location, new Pack.ResourcesSupplier() {
            @Override
            public PackResources openPrimary(PackLocationInfo info) {
                return new EchoTexturePack(info);
            }

            @Override
            public PackResources openFull(PackLocationInfo info, Pack.Metadata metadata) {
                return new EchoTexturePack(info);
            }
        }, PackType.CLIENT_RESOURCES, new PackSelectionConfig(true, Pack.Position.BOTTOM, false));
        if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
        }
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getResource(PackType type, ResourceLocation location) {
        if (type != PackType.CLIENT_RESOURCES || !location.getNamespace().equals(EchoDiving.MOD_ID)) {
            return null;
        }
        return supplier(location.getPath());
    }

    @Override
    public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
        if (type != PackType.CLIENT_RESOURCES || !namespace.equals(EchoDiving.MOD_ID)) {
            return;
        }
        String prefix = path.endsWith("/") ? path : path + "/";
        for (String texture : EchoTextures.paths()) {
            if (texture.startsWith(prefix)) {
                IoSupplier<InputStream> supplier = supplier(texture);
                if (supplier != null) {
                    output.accept(EchoDiving.id(texture), supplier);
                }
            }
        }
    }

    @Nullable
    private static IoSupplier<InputStream> supplier(String path) {
        byte[] png = EchoTextures.get(path);
        return png == null ? null : () -> new ByteArrayInputStream(png);
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return type == PackType.CLIENT_RESOURCES ? Set.of(EchoDiving.MOD_ID) : Set.of();
    }

    @SuppressWarnings("unchecked")
    @Nullable
    @Override
    public <T> T getMetadataSection(MetadataSectionSerializer<T> serializer) {
        return serializer.getMetadataSectionName().equals("pack") ? (T) META : null;
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getRootResource(String... paths) {
        return null;
    }

    @Override
    public void close() {}
}
