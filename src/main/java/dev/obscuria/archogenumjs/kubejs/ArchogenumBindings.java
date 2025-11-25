package dev.obscuria.archogenumjs.kubejs;

import dev.obscuria.archogenum.server.ServerGeneticProfile;
import dev.obscuria.archogenum.server.ServerGenetics;
import dev.obscuria.archogenum.world.genetics.GeneInstance;
import dev.obscuria.archogenum.world.genetics.Xenotype;
import dev.obscuria.archogenum.world.genetics.basis.Gene;
import dev.obscuria.archogenum.world.genetics.resource.GeneticProfile;
import dev.obscuria.archogenum.world.genetics.resource.ILivingExtension;
import dev.obscuria.archogenum.world.genetics.resource.ProfileDiscoveries;
import dev.obscuria.archogenum.world.genetics.resource.ProfileXenotypes;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Locale;

public class ArchogenumBindings {

    public static boolean hasGene(Entity entity, String geneId) {
        if (entity instanceof LivingEntity living) {
            return hasGene(living, geneId);
        }
        return false;
    }

    public static boolean hasGene(LivingEntity living, String geneId) {
        if (living == null || geneId == null || geneId.isEmpty()) {
            return false;
        }
        ResourceLocation target = ResourceLocation.tryParse(geneId);
        if (target == null) {
            return false;
        }
        for (GeneInstance instance : getGeneInstances(living)) {
            Holder<Gene> holder = instance.gene();
            if (holder == null) {
                continue;
            }
            Optional<ResourceKey<Gene>> key = holder.unwrapKey();
            if (key.isEmpty()) {
                continue;
            }
            ResourceLocation id = key.get().location();
            if (id.equals(target)) {
                return true;
            }
        }
        return false;
    }

    public static List<String> getGenes(Entity entity) {
        if (entity instanceof LivingEntity living) {
            return getGenes(living);
        }
        return Collections.emptyList();
    }

    public static List<String> getGenes(LivingEntity living) {
        if (living == null) {
            return Collections.emptyList();
        }
        List<String> result = new ArrayList<>();
        for (GeneInstance instance : getGeneInstances(living)) {
            Holder<Gene> holder = instance.gene();
            if (holder == null) {
                continue;
            }
            Optional<ResourceKey<Gene>> key = holder.unwrapKey();
            if (key.isEmpty()) {
                continue;
            }
            ResourceLocation id = key.get().location();
            result.add(id.toString());
        }
        return result;
    }

    private static List<GeneInstance> getGeneInstances(LivingEntity living) {
        List<GeneInstance> instances = new ArrayList<>();
        for (Xenotype xenotype : getXenotypes(living)) {
            List<GeneInstance> genes = xenotype.genes();
            if (genes != null) {
                instances.addAll(genes);
            }
        }
        return instances;
    }

    private static List<Xenotype> getXenotypes(LivingEntity living) {
        if (living == null) {
            return Collections.emptyList();
        }
        List<Xenotype> xenotypes = new ArrayList<>();
        if (living instanceof ILivingExtension extension) {
            Xenotype xenotype = extension.archo$getXenotype();
            if (xenotype != null && !xenotype.isEmpty()) {
                xenotypes.add(xenotype);
            }
        }
        if (living instanceof Player player) {
            GeneticProfile profile = ServerGenetics.INSTANCE.profileOf(player);
            if (profile != null) {
                ProfileXenotypes profileXenotypes = profile.xenotypes();
                if (profileXenotypes != null && profileXenotypes.xenotypes() != null) {
                    for (Xenotype xenotype : profileXenotypes.xenotypes()) {
                        if (xenotype != null && !xenotype.isEmpty()) {
                            xenotypes.add(xenotype);
                        }
                    }
                }
            }
        }
        return xenotypes;
    }

    public static List<String> getGeneDisplayNames(Entity entity) {
        if (entity instanceof LivingEntity living) {
            return getGeneDisplayNames(living);
        }
        return Collections.emptyList();
    }

    public static List<String> getGeneDisplayNames(LivingEntity living) {
        if (living == null) {
            return Collections.emptyList();
        }
        List<String> result = new ArrayList<>();
        for (GeneInstance instance : getGeneInstances(living)) {
            Holder<Gene> holder = instance.gene();
            if (holder == null) {
                continue;
            }
            Gene gene = holder.value();
            if (gene == null) {
                continue;
            }
            result.add(gene.getDisplayName(holder).getString());
        }
        return result;
    }

    public static List<String> getGeneDescriptions(Entity entity) {
        if (entity instanceof LivingEntity living) {
            return getGeneDescriptions(living);
        }
        return Collections.emptyList();
    }

    public static List<String> getGeneDescriptions(LivingEntity living) {
        if (living == null) {
            return Collections.emptyList();
        }
        List<String> result = new ArrayList<>();
        for (GeneInstance instance : getGeneInstances(living)) {
            Holder<Gene> holder = instance.gene();
            if (holder == null) {
                continue;
            }
            Gene gene = holder.value();
            if (gene == null) {
                continue;
            }
            result.add(gene.getDescription(holder).getString());
        }
        return result;
    }

    public static List<String> getGeneCategories(Entity entity) {
        if (entity instanceof LivingEntity living) {
            return getGeneCategories(living);
        }
        return Collections.emptyList();
    }

    public static List<String> getGeneCategories(LivingEntity living) {
        if (living == null) {
            return Collections.emptyList();
        }
        List<String> result = new ArrayList<>();
        for (GeneInstance instance : getGeneInstances(living)) {
            Holder<Gene> holder = instance.gene();
            if (holder == null) {
                continue;
            }
            Gene gene = holder.value();
            if (gene == null || gene.category() == null) {
                continue;
            }
            result.add(gene.category().name().toLowerCase(Locale.ROOT));
        }
        return result;
    }

    public static boolean hasAnyGene(Entity entity, String... geneIds) {
        if (entity instanceof LivingEntity living) {
            return hasAnyGene(living, geneIds);
        }
        return false;
    }

    public static boolean hasAnyGene(LivingEntity living, String... geneIds) {
        if (living == null || geneIds == null || geneIds.length == 0) {
            return false;
        }
        for (String id : geneIds) {
            if (id != null && !id.isEmpty() && hasGene(living, id)) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasArchogene(Entity entity) {
        if (entity instanceof LivingEntity living) {
            return hasArchogene(living);
        }
        return false;
    }

    public static boolean hasArchogene(LivingEntity living) {
        if (living == null) {
            return false;
        }
        for (Xenotype xenotype : getXenotypes(living)) {
            if (xenotype.hasArchogene()) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasCustomTag(Entity entity, String tagId) {
        if (entity instanceof LivingEntity living) {
            return hasCustomTag(living, tagId);
        }
        return false;
    }

    public static boolean hasCustomTag(LivingEntity living, String tagId) {
        if (living == null || tagId == null || tagId.isEmpty()) {
            return false;
        }
        ResourceLocation tag = ResourceLocation.tryParse(tagId);
        if (tag == null) {
            return false;
        }
        for (Xenotype xenotype : getXenotypes(living)) {
            if (xenotype.hasCustomTag(tag)) {
                return true;
            }
        }
        return false;
    }

    public static boolean knowsGene(Entity entity, String geneId) {
        if (entity instanceof Player player) {
            return knowsGene(player, geneId);
        }
        return false;
    }

    public static boolean knowsGene(Player player, String geneId) {
        if (player == null || geneId == null || geneId.isEmpty()) {
            return false;
        }
        ResourceLocation target = ResourceLocation.tryParse(geneId);
        if (target == null) {
            return false;
        }
        GeneticProfile profile = ServerGenetics.INSTANCE.profileOf(player);
        if (profile == null) {
            return false;
        }
        ProfileDiscoveries discoveries = profile.discoveries();
        if (discoveries == null || discoveries.knownGenes() == null) {
            return false;
        }
        for (ResourceLocation id : discoveries.knownGenes()) {
            if (id.equals(target)) {
                return true;
            }
        }
        return false;
    }

    public static List<String> getKnownGenes(Entity entity) {
        if (entity instanceof Player player) {
            return getKnownGenes(player);
        }
        return Collections.emptyList();
    }

    public static List<String> getKnownGenes(Player player) {
        if (player == null) {
            return Collections.emptyList();
        }
        GeneticProfile profile = ServerGenetics.INSTANCE.profileOf(player);
        if (profile == null) {
            return Collections.emptyList();
        }
        ProfileDiscoveries discoveries = profile.discoveries();
        if (discoveries == null || discoveries.knownGenes() == null) {
            return Collections.emptyList();
        }
        List<String> result = new ArrayList<>();
        for (ResourceLocation id : discoveries.knownGenes()) {
            result.add(id.toString());
        }
        return result;
    }

    public static boolean discoverGene(Entity entity, String geneId) {
        if (entity instanceof Player player) {
            return discoverGene(player, geneId);
        }
        return false;
    }

    public static boolean discoverGene(Player player, String geneId) {
        if (player == null || geneId == null || geneId.isEmpty()) {
            return false;
        }
        ResourceLocation target = ResourceLocation.tryParse(geneId);
        if (target == null) {
            return false;
        }
        GeneticProfile profile = ServerGenetics.INSTANCE.profileOf(player);
        if (profile == null) {
            return false;
        }
        ProfileDiscoveries discoveries = profile.discoveries();
        if (discoveries == null || discoveries.knownGenes() == null) {
            return false;
        }
        List<ResourceLocation> known = new ArrayList<>(discoveries.knownGenes());
        if (known.contains(target)) {
            return false;
        }
        known.add(target);
        ProfileDiscoveries updated = ProfileDiscoveries.load(known);
        discoveries.updateFrom(updated);
        if (profile instanceof ServerGeneticProfile serverProfile) {
            serverProfile.sync();
        }
        return true;
    }

    public static boolean forgetGene(Entity entity, String geneId) {
        if (entity instanceof Player player) {
            return forgetGene(player, geneId);
        }
        return false;
    }

    public static boolean forgetGene(Player player, String geneId) {
        if (player == null || geneId == null || geneId.isEmpty()) {
            return false;
        }
        ResourceLocation target = ResourceLocation.tryParse(geneId);
        if (target == null) {
            return false;
        }
        GeneticProfile profile = ServerGenetics.INSTANCE.profileOf(player);
        if (profile == null) {
            return false;
        }
        ProfileDiscoveries discoveries = profile.discoveries();
        if (discoveries == null || discoveries.knownGenes() == null) {
            return false;
        }
        List<ResourceLocation> known = new ArrayList<>(discoveries.knownGenes());
        if (!known.remove(target)) {
            return false;
        }
        ProfileDiscoveries updated = ProfileDiscoveries.load(known);
        discoveries.updateFrom(updated);
        if (profile instanceof ServerGeneticProfile serverProfile) {
            serverProfile.sync();
        }
        return true;
    }

    public static boolean clearKnownGenes(Entity entity) {
        if (entity instanceof Player player) {
            return clearKnownGenes(player);
        }
        return false;
    }

    public static boolean clearKnownGenes(Player player) {
        if (player == null) {
            return false;
        }
        GeneticProfile profile = ServerGenetics.INSTANCE.profileOf(player);
        if (profile == null) {
            return false;
        }
        ProfileDiscoveries discoveries = profile.discoveries();
        if (discoveries == null) {
            return false;
        }
        ProfileDiscoveries updated = ProfileDiscoveries.empty();
        discoveries.updateFrom(updated);
        if (profile instanceof ServerGeneticProfile serverProfile) {
            serverProfile.sync();
        }
        return true;
    }
}
