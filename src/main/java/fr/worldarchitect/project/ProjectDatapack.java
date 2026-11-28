package fr.worldarchitect.project;
import java.nio.file.*;
import java.io.IOException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

public final class ProjectDatapack {
 private ProjectDatapack(){}
 public static void unstage(MinecraftServer server, Project project) throws IOException {
  if(!server.isSameThread()) throw new IllegalStateException("Server thread required");
  Path root=server.getWorldPath(LevelResource.DATAPACK_DIR).toAbsolutePath().normalize();
  Path target=root.resolve("worldarchitect_projects/data/worldarchitect/dimension")
    .resolve(project.dimensionId().substring("worldarchitect:".length())+".json");
  Path current=root;
  if(Files.isSymbolicLink(current))throw new IOException("Symbolic link datapack root");
  for(Path part:root.relativize(target)){
   current=current.resolve(part);
   if(Files.isSymbolicLink(current))throw new IOException("Symbolic link datapack path");
  }
  Files.deleteIfExists(target);
 }
 public static void stage(MinecraftServer server, Project project) throws IOException {
  if(!server.isSameThread()) throw new IllegalStateException("Server thread required");
  Path pack=server.getWorldPath(LevelResource.DATAPACK_DIR).resolve("worldarchitect_projects");
  Files.createDirectories(pack);
  Path metadata=pack.resolve("pack.mcmeta");
  if(Files.notExists(metadata)){
   Files.writeString(metadata,"{\"pack\":{\"pack_format\":48,\"description\":\"World Architect project dimensions\"}}",StandardOpenOption.CREATE_NEW);
  }
  DimensionDefinitions.stage(project,pack);
 }
}
