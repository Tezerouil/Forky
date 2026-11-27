package studio.heavyblock.forky.model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityProcessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class ModelManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(ModelManager.class);
    private static final ModelManager INSTANCE = new ModelManager();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Map<String, CustomModel> models = new ConcurrentHashMap<>();
    private final Map<String, List<ActiveModelInstance>> activeInstances = new ConcurrentHashMap<>();
    private final File modelsDir = new File("models");
    private MinecraftServer server;

    private ModelManager() {
    }

    public static ModelManager getInstance() {
        return INSTANCE;
    }

    public void init(MinecraftServer server) {
        this.server = server;
        if (!modelsDir.exists()) {
            modelsDir.mkdirs();
        }
        loadAll();
    }

    public MinecraftServer getServer() {
        return server;
    }

    public Collection<CustomModel> getModels() {
        return Collections.unmodifiableCollection(models.values());
    }

    public CustomModel getModel(String name) {
        if (name == null) return null;
        return models.get(name.toLowerCase());
    }

    public List<ActiveModelInstance> getActiveInstances(String modelName) {
        if (modelName == null) return Collections.emptyList();
        List<ActiveModelInstance> list = activeInstances.get(modelName.toLowerCase());
        return list != null ? list : Collections.emptyList();
    }

    public void loadAll() {
        models.clear();
        if (!modelsDir.exists()) return;

        File[] files = modelsDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".json"));
        if (files == null) return;

        for (File file : files) {
            String name = file.getName().substring(0, file.getName().length() - 5).toLowerCase();
            try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
                JsonElement element = JsonParser.parseReader(reader);
                if (element != null && element.isJsonObject()) {
                    CustomModel model = parseModel(name, element.getAsJsonObject());
                    if (model != null) {
                        models.put(name, model);
                        LOGGER.info("[Forky-Models] Loaded model '{}' ({} passengers, {} animations)",
                            name, model.getPassengers().size(), model.getAnimations().size());
                    }
                }
            } catch (Exception e) {
                LOGGER.error("[Forky-Models] Failed to load model file {}", file.getName(), e);
            }
        }
    }

    public CustomModel parseModel(String name, JsonObject root) {
        JsonObject content = root;
        if (root.has("content") && root.get("content").isJsonObject()) {
            content = root.getAsJsonObject("content");
        }

        String version = content.has("version") ? content.get("version").getAsString() : "1.21.11";
        String type = content.has("type") ? content.get("type").getAsString() : "modelOnly";
        String projectId = content.has("project_id") ? content.get("project_id").getAsString() : null;

        List<String> rawPassengers = new ArrayList<>();
        if (content.has("passengers") && content.get("passengers").isJsonArray()) {
            JsonArray arr = content.getAsJsonArray("passengers");
            for (JsonElement el : arr) {
                if (el.isJsonPrimitive()) {
                    rawPassengers.add(el.getAsString());
                }
            }
        }
        List<String> passengers = CustomModel.extractEntitySnbtList(rawPassengers);

        Map<String, ModelAnimation> animations = new HashMap<>();
        JsonObject datapack = content.has("datapack") && content.get("datapack").isJsonObject()
            ? content.getAsJsonObject("datapack") : null;
        JsonObject meta = content.has("meta") && content.get("meta").isJsonObject()
            ? content.getAsJsonObject("meta") : null;

        JsonObject animKeyframes = datapack != null && datapack.has("anim_keyframes") && datapack.get("anim_keyframes").isJsonObject()
            ? datapack.getAsJsonObject("anim_keyframes") : null;
        JsonObject soundKeyframes = datapack != null && datapack.has("sound_keyframes") && datapack.get("sound_keyframes").isJsonObject()
            ? datapack.getAsJsonObject("sound_keyframes") : null;
        JsonObject metaAnimations = meta != null && meta.has("animations") && meta.get("animations").isJsonObject()
            ? meta.getAsJsonObject("animations") : null;

        if (animKeyframes != null) {
            for (String animKey : animKeyframes.keySet()) {
                JsonObject framesObj = animKeyframes.getAsJsonObject(animKey);
                Map<Integer, List<String>> frames = new HashMap<>();
                for (String frameStr : framesObj.keySet()) {
                    try {
                        int frameIdx = Integer.parseInt(frameStr);
                        List<String> cmds = new ArrayList<>();
                        JsonElement cmdEl = framesObj.get(frameStr);
                        if (cmdEl.isJsonArray()) {
                            for (JsonElement c : cmdEl.getAsJsonArray()) {
                                cmds.add(c.getAsString());
                            }
                        } else if (cmdEl.isJsonPrimitive()) {
                            cmds.add(cmdEl.getAsString());
                        }
                        frames.put(frameIdx, cmds);
                    } catch (NumberFormatException ignored) {
                    }
                }

                Map<Integer, List<String>> sounds = new HashMap<>();
                if (soundKeyframes != null && soundKeyframes.has(animKey)) {
                    JsonObject soundObj = soundKeyframes.getAsJsonObject(animKey);
                    for (String soundStr : soundObj.keySet()) {
                        try {
                            int sIdx = Integer.parseInt(soundStr);
                            List<String> sCmds = new ArrayList<>();
                            JsonElement sEl = soundObj.get(soundStr);
                            if (sEl.isJsonArray()) {
                                for (JsonElement sc : sEl.getAsJsonArray()) {
                                    sCmds.add(sc.getAsString());
                                }
                            }
                            sounds.put(sIdx, sCmds);
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }

                String displayName = animKey;
                int duration = 20;
                int step = 2;
                if (metaAnimations != null && metaAnimations.has(animKey)) {
                    JsonObject mObj = metaAnimations.getAsJsonObject(animKey);
                    if (mObj.has("name")) displayName = mObj.get("name").getAsString();
                    if (mObj.has("durationTicks")) duration = mObj.get("durationTicks").getAsInt();
                    if (mObj.has("stepTicks")) step = mObj.get("stepTicks").getAsInt();
                }

                animations.put(animKey.toLowerCase(), new ModelAnimation(animKey, displayName, duration, step, frames, sounds));
            }
        }

        return new CustomModel(name.toLowerCase(), version, type, projectId, passengers, animations);
    }

    public void importFromBde(CommandSender sender, String exportId, String rawName) {
        final String name = rawName.toLowerCase().replaceAll("[^a-z0-9_-]", "");
        if (name.isBlank()) {
            sender.sendMessage(Component.text("Nom de modèle invalide (lettres, chiffres, tirets uniquement).", NamedTextColor.RED));
            return;
        }

        sender.sendMessage(Component.text("Connexion à l'API BDEngine pour le modèle " + exportId + "...", NamedTextColor.GRAY));

        CompletableFuture.runAsync(() -> {
            String[] endpoints = new String[]{
                "https://www.block-display.com/server-api/?id=" + exportId + "&tag=" + name,
                "https://block-display.com/server-api/?id=" + exportId + "&tag=" + name
            };

            String responseBody = null;
            int lastCode = 0;
            String errorMsg = null;

            for (String endpoint : endpoints) {
                try {
                    URL url = URI.create(endpoint).toURL();
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setRequestProperty("User-Agent", "ForkyServer/1.21.11");
                    conn.setConnectTimeout(8000);
                    conn.setReadTimeout(10000);

                    lastCode = conn.getResponseCode();
                    if (lastCode == 200) {
                        try (InputStreamReader isr = new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)) {
                            StringBuilder sb = new StringBuilder();
                            char[] buf = new char[4096];
                            int read;
                            while ((read = isr.read(buf)) != -1) {
                                sb.append(buf, 0, read);
                            }
                            responseBody = sb.toString();
                            break;
                        }
                    } else if (lastCode == 404) {
                        errorMsg = "L'ID de modèle n'existe pas ou a expiré (validité 10 min après l'export dans BDEngine).";
                    } else if (lastCode == 429) {
                        errorMsg = "Limite de requêtes atteinte (Rate limit), réessayez dans un instant.";
                    } else {
                        errorMsg = "Code HTTP " + lastCode + " renvoyé par BDEngine.";
                    }
                } catch (Exception e) {
                    errorMsg = e.getMessage();
                }
            }

            if (responseBody == null) {
                sender.sendMessage(Component.text("Échec de l'import : " + (errorMsg != null ? errorMsg : "Impossible de contacter BDEngine"), NamedTextColor.RED));
                return;
            }

            try {
                JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
                CustomModel model = parseModel(name, json);
                if (model == null || model.getPassengers().isEmpty()) {
                    sender.sendMessage(Component.text("Le modèle reçu ne contient aucune entité d'affichage (passagers vides).", NamedTextColor.RED));
                    return;
                }

                // Normalize passengers in JSON to save clean Minecraft 1.21 SNBT on disk
                if (json.has("content") && json.get("content").isJsonObject()) {
                    JsonObject c = json.getAsJsonObject("content");
                    if (c.has("passengers") && c.get("passengers").isJsonArray()) {
                        JsonArray newArr = new JsonArray();
                        for (String p : model.getPassengers()) {
                            newArr.add(p);
                        }
                        c.add("passengers", newArr);
                    }
                }

                File file = new File(modelsDir, name + ".json");
                try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
                    writer.write(GSON.toJson(json));
                }

                models.put(name, model);
                sender.sendMessage(Component.text("Modèle '" + name + "' importé avec succès !", NamedTextColor.GREEN));
                sender.sendMessage(Component.text("→ " + model.getPassengers().size() + " parties visuelles, "
                    + model.getAnimations().size() + " animation(s). Tapez /forky model pour l'ouvrir.", NamedTextColor.YELLOW));
            } catch (Exception e) {
                sender.sendMessage(Component.text("Erreur lors de la lecture du JSON reçu : " + e.getMessage(), NamedTextColor.RED));
                LOGGER.error("Failed to parse BDEngine model JSON", e);
            }
        });
    }

    public boolean spawnModel(Player player, String modelName) {
        CustomModel model = getModel(modelName);
        if (model == null) {
            player.sendMessage(Component.text("Modèle inconnu : " + modelName, NamedTextColor.RED));
            return false;
        }

        try {
            ServerLevel level = ((CraftWorld) player.getWorld()).getHandle();
            org.bukkit.Location loc = player.getLocation();
            final double x = loc.getX();
            final double y = loc.getY();
            final double z = loc.getZ();
            final float yaw = loc.getYaw();

            // 1. Create root interaction entity (serves as the single master group pivot for all parts)
            CompoundTag markerTag = TagParser.parseCompoundFully(
                "{id:\"minecraft:interaction\",width:0.01f,height:0.01f,response:0b,Tags:[\"" + model.getName() + "_root\",\"" + model.getName() + "\",\"forky_model\"]}"
            );

            Entity root = EntityType.loadEntityRecursive(markerTag, level, EntitySpawnReason.COMMAND, entity -> {
                entity.snapTo(x, y, z, yaw, 0.0f);
                entity.setUUID(java.util.UUID.randomUUID());
                entity.spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.COMMAND;
                return entity;
            });

            if (root == null) {
                player.sendMessage(Component.text("Impossible de créer l'entité racine du modèle.", NamedTextColor.RED));
                return false;
            }

            level.addFreshEntity(root, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.COMMAND);

            List<UUID> spawnedUuids = new ArrayList<>();
            spawnedUuids.add(root.getUUID());

            // 2. Spawn each visual display entity and bind it to the master root group
            int visualCount = 0;
            for (String entitySnbt : model.getPassengers()) {
                String sanitized = CustomModel.sanitizeSnbt(entitySnbt);
                CompoundTag entityTag = TagParser.parseCompoundFully(sanitized);

                Entity displayEntity = EntityType.loadEntityRecursive(entityTag, level, EntitySpawnReason.COMMAND, entity -> {
                    entity.snapTo(x, y, z, yaw, 0.0f);
                    entity.setUUID(java.util.UUID.randomUUID());
                    entity.spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.COMMAND;
                    entity.addTag(model.getName());
                    entity.addTag("forky_model");
                    return entity;
                });

                if (displayEntity != null) {
                    level.addFreshEntity(displayEntity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.COMMAND);
                    displayEntity.startRiding(root, true, false);
                    spawnedUuids.add(displayEntity.getUUID());
                    visualCount++;
                }
            }

            ActiveModelInstance instance = new ActiveModelInstance(root.getUUID(), spawnedUuids, model, level, model.getName());
            activeInstances.computeIfAbsent(model.getName(), k -> new ArrayList<>()).add(instance);

            if (model.hasAnimations()) {
                ModelAnimation firstAnim = model.getAnimations().values().iterator().next();
                instance.startAnimation(firstAnim, true);
            }

            player.sendMessage(Component.text("Modèle '" + model.getName() + "' invoqué (" + visualCount + " parties visuelles) !", NamedTextColor.GREEN));
            return true;
        } catch (Exception e) {
            player.sendMessage(Component.text("Erreur lors de l'invocation : " + e.getMessage(), NamedTextColor.RED));
            LOGGER.error("Error spawning model {}", modelName, e);
            return false;
        }
    }

    public int despawnModel(CommandSender sender, String modelName) {
        String key = modelName.toLowerCase();
        List<ActiveModelInstance> list = activeInstances.remove(key);
        int count = 0;
        if (list != null) {
            for (ActiveModelInstance instance : list) {
                instance.despawn();
                count++;
            }
        }

        if (sender instanceof Player player) {
            ServerLevel level = ((CraftWorld) player.getWorld()).getHandle();
            for (Entity e : level.getAllEntities()) {
                if (e.getTags().contains(key) || e.getTags().contains(key + "_root")) {
                    e.discard();
                    count++;
                }
            }
        }

        sender.sendMessage(Component.text(count + " entité(s) du modèle '" + key + "' despawnée(s).", NamedTextColor.YELLOW));
        return count;
    }

    public void deleteModel(String modelName) {
        String key = modelName.toLowerCase();
        despawnModel(this.server != null ? this.server.server.getConsoleSender() : null, key);
        models.remove(key);
        File file = new File(modelsDir, key + ".json");
        if (file.exists()) {
            file.delete();
        }
    }

    public void startAnimation(String modelName, String animKey, boolean loop) {
        List<ActiveModelInstance> list = activeInstances.get(modelName.toLowerCase());
        CustomModel model = getModel(modelName);
        if (model == null || list == null || list.isEmpty()) return;

        ModelAnimation anim = model.getAnimation(animKey.toLowerCase());
        if (anim == null) return;

        for (ActiveModelInstance instance : list) {
            instance.startAnimation(anim, loop);
        }
    }

    public void stopAnimation(String modelName) {
        List<ActiveModelInstance> list = activeInstances.get(modelName.toLowerCase());
        if (list == null) return;
        for (ActiveModelInstance instance : list) {
            instance.stopAnimation();
        }
    }

    public void toggleLoop(String modelName) {
        List<ActiveModelInstance> list = activeInstances.get(modelName.toLowerCase());
        if (list == null) return;
        for (ActiveModelInstance instance : list) {
            instance.toggleLooping();
        }
    }

    public void tick() {
        if (activeInstances.isEmpty()) return;

        for (List<ActiveModelInstance> list : activeInstances.values()) {
            list.removeIf(instance -> {
                Entity root = instance.getServerLevel().getEntity(instance.getRootEntityUuid());
                if (root == null || root.isRemoved()) {
                    return true;
                }
                instance.tick();
                return false;
            });
        }
    }
}
