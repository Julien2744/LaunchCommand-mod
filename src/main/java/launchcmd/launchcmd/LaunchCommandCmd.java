package launchcmd.launchcmd;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Collection;

public class LaunchCommandCmd {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("launch")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(
                        Commands.argument("targets", EntityArgument.entities())
                                .then(
                                        Commands.literal("addMotion")
                                                .then(
                                                        Commands.argument("motionX", FloatArgument.floatArg())
                                                                .then(
                                                                        Commands.argument("motionY", FloatArgument.floatArg())
                                                                                .then(
                                                                                        Commands.argument("motionZ", FloatArgument.floatArg())
                                                                                                .executes(context -> launchAddMotion(
                                                                                                        context.getSource(),
                                                                                                        EntityArgument.getEntities(context, "targets"),
                                                                                                        FloatArgument.getFloat(context, "motionX"),
                                                                                                        FloatArgument.getFloat(context, "motionY"),
                                                                                                        FloatArgument.getFloat(context, "motionZ"))
                                                                                                )
                                                                                )
                                                                )
                                                )
                                )
                                .then(
                                        Commands.literal("setMotion")
                                                .then(
                                                        Commands.argument("motionX", FloatArgument.floatArg())
                                                                .then(
                                                                        Commands.argument("motionY", FloatArgument.floatArg())
                                                                                .then(
                                                                                        Commands.argument("motionZ", FloatArgument.floatArg())
                                                                                                .executes(context -> launchSetMotion(
                                                                                                        context.getSource(),
                                                                                                        EntityArgument.getEntities(context, "targets"),
                                                                                                        FloatArgument.getFloat(context, "motionX"),
                                                                                                        FloatArgument.getFloat(context, "motionY"),
                                                                                                        FloatArgument.getFloat(context, "motionZ"))
                                                                                                )
                                                                                )
                                                                )
                                                )
                                )
                                .then(
                                        Commands.literal("looking")
                                                .then(
                                                        Commands.argument("force", FloatArgument.floatArg())
                                                                .executes(context -> launchLooking(
                                                                        context.getSource(),
                                                                        EntityArgument.getEntities(context, "targets"),
                                                                        FloatArgument.getFloat(context, "force")
                                                                ))
                                                )
                                )
                                .then(
                                        Commands.literal("setMotionX")
                                                .then(
                                                        Commands.argument("motionX", FloatArgument.floatArg())
                                                                .executes(context -> launchSetMotionX(
                                                                        context.getSource(),
                                                                        EntityArgument.getEntities(context, "targets"),
                                                                        FloatArgument.getFloat(context, "motionX")
                                                                ))
                                                )
                                )
                                .then(
                                        Commands.literal("setMotionY")
                                                .then(
                                                        Commands.argument("motionY", FloatArgument.floatArg())
                                                                .executes(context -> launchSetMotionY(
                                                                        context.getSource(),
                                                                        EntityArgument.getEntities(context, "targets"),
                                                                        FloatArgument.getFloat(context, "motionY")
                                                                ))
                                                )
                                )
                                .then(
                                        Commands.literal("setMotionZ")
                                                .then(
                                                        Commands.argument("motionZ", FloatArgument.floatArg())
                                                                .executes(context -> launchSetMotionZ(
                                                                        context.getSource(),
                                                                        EntityArgument.getEntities(context, "targets"),
                                                                        FloatArgument.getFloat(context, "motionZ")
                                                                ))
                                                )
                                )
                                .then(
                                        Commands.literal("looking")
                                                .then(
                                                        Commands.argument("force", FloatArgument.floatArg())
                                                                .executes(context -> launchLooking(
                                                                        context.getSource(),
                                                                        EntityArgument.getEntities(context, "targets"),
                                                                        FloatArgument.getFloat(context, "force")
                                                                ))
                                                )
                                )
                                .then(
                                        Commands.literal("toward")
                                                .then(
                                                        Commands.argument("location", Vec3Argument.vec3())
                                                                .then(
                                                                        Commands.argument("force", FloatArgument.floatArg())
                                                                                .executes(context -> launchTowardBlock(
                                                                                        context.getSource(),
                                                                                        EntityArgument.getEntities(context, "targets"),
                                                                                        Vec3Argument.getCoordinates(context, "location"),
                                                                                        FloatArgument.getFloat(context, "force"))
                                                                                )

                                                                )
                                                )
                                                .then(
                                                        Commands.argument("entity", EntityArgument.entity())
                                                                .then(
                                                                        Commands.argument("force", FloatArgument.floatArg())
                                                                                .executes(context -> launchTowardEntity(
                                                                                        context.getSource(),
                                                                                        EntityArgument.getEntities(context, "targets"),
                                                                                        EntityArgument.getEntity(context, "entity"),
                                                                                        FloatArgument.getFloat(context, "force"))
                                                                                )

                                                                )
                                                )
                                )
                )
        );
    }

    /* Functions to remove repetition */
    // I don't really know much about java, but I thought the entity argument would be a copy when calling the function
    private static void updateEntity(Entity entity) {
        // this was taken in ApplyEntityImpulse.java

        if (entity instanceof ServerPlayer player) {
            player.connection.send(new ClientboundSetEntityMotionPacket(entity));
            entity.syncVelocity = false;
        } else {
            entity.syncVelocity = true;
        }

        if (entity instanceof LivingEntity livingEntity) {
            livingEntity.applyPostImpulseGraceTime(10);
        }
    }

    private static void sendCommandSuccess(CommandSourceStack source, Collection<? extends Entity> entitiesToLaunch) {
        if(entitiesToLaunch.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.launchcmd.launchadd.success.single", entitiesToLaunch.iterator().next().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.launchcmd.launchadd.success.multiple", entitiesToLaunch.size()), true);
        }
    }

    private static float degreeToRadian_pitch(float degree) {
        return (float)((-degree * (Math.PI / 180.0f)) + Math.PI / 2);
    }

    private static float degreeToRadian_yaw(float degree) {
        return (float)((degree * (Math.PI / 180.0f)) + Math.PI / 2);
    }

    /* Behavior of the commands */
    private static int launchAddMotion(CommandSourceStack source, Collection<? extends Entity> entitiesToLaunch, float motX, float motY, float motZ) {
        for (Entity entity : entitiesToLaunch) {
            Vec3 motion = new Vec3(motX, motY, motZ);
            entity.addDeltaMovement(motion);

            updateEntity(entity);
        }

        sendCommandSuccess(source, entitiesToLaunch);

        return entitiesToLaunch.size();
    }
    private static int launchSetMotion(CommandSourceStack source, Collection<? extends Entity> entitiesToLaunch, float motX, float motY, float motZ) {
        for (Entity entity : entitiesToLaunch) {
            entity.setDeltaMovement(motX, motY, motZ);

            updateEntity(entity);
        }

        sendCommandSuccess(source, entitiesToLaunch);

        return entitiesToLaunch.size();
    }

    private static int launchLooking(CommandSourceStack source, Collection<? extends Entity> entitiesToLaunch, float force) {
        //angle is in degree, we need to convert it to radian
        float sourcePitch = degreeToRadian_pitch(source.getRotation().x);
        float sourceYaw = degreeToRadian_yaw(source.getRotation().y);

        for (Entity entity : entitiesToLaunch) {
            Vec3 motion = new Vec3(
                    force * (Math.cos(sourceYaw)*Math.sin(sourcePitch)),
                    force * Math.sin(sourcePitch - Math.PI / 2),
                    force * (Math.sin(sourceYaw)*Math.sin(sourcePitch)));
            entity.addDeltaMovement(motion);

            updateEntity(entity);
        }

        sendCommandSuccess(source, entitiesToLaunch);

        return entitiesToLaunch.size();
    }

    private static int launchTowardBlock(CommandSourceStack source, Collection<? extends Entity> entitiesToLaunch, Coordinates coordinates, float force) {
        Vec3 coord = coordinates.getPosition(source);

        for (Entity entity : entitiesToLaunch) {

            // this was literally taken from "net.minecraft.commands.CommandSourceStack facing" function to achieve similar result to /execute ... facing command
            Vec3 entityPos = entity.position();
            double d = coord.x - entityPos.x;
            double e = coord.y - entityPos.y;
            double f = coord.z - entityPos.z;

            double g = Math.sqrt(d * d + f * f);
            float newPitch = Mth.wrapDegrees((float)(-(Mth.atan2(e, g) * 180.0F / (float)Math.PI)));
            float newYaw = Mth.wrapDegrees((float)(Mth.atan2(f, d) * 180.0F / (float)Math.PI) - 90.0F);

            //convert new rotation (degree) to radiant
            //this is so inefficient sorry to anyone readying this
            newPitch = degreeToRadian_pitch(newPitch);
            newYaw= degreeToRadian_yaw(newYaw);

            Vec3 motion = new Vec3(
                    force * (Math.cos(newYaw)*Math.sin(newPitch)),
                    force * Math.sin(newPitch - Math.PI / 2),
                    force * (Math.sin(newYaw)*Math.sin(newPitch)));
            entity.addDeltaMovement(motion);

            updateEntity(entity);
        }

        sendCommandSuccess(source, entitiesToLaunch);

        return entitiesToLaunch.size();
    }

    private static int launchTowardEntity(CommandSourceStack source, Collection<? extends Entity> entitiesToLaunch, Entity toEntity, float force) {
        Vec3 coord = toEntity.position();

        for (Entity entity : entitiesToLaunch) {

            // this was literally taken from "net.minecraft.commands.CommandSourceStack facing" function to achieve similar result to /execute ... facing command
            Vec3 entityPos = entity.position();
            double d = coord.x - entityPos.x;
            double e = coord.y - entityPos.y;
            double f = coord.z - entityPos.z;

            double g = Math.sqrt(d * d + f * f);
            float newPitch = Mth.wrapDegrees((float)(-(Mth.atan2(e, g) * 180.0F / (float)Math.PI)));
            float newYaw = Mth.wrapDegrees((float)(Mth.atan2(f, d) * 180.0F / (float)Math.PI) - 90.0F);

            //convert new rotation (degree) to radiant
            //this is so inefficient sorry to everyone readying this
            newPitch = degreeToRadian_pitch(newPitch);
            newYaw= degreeToRadian_yaw(newYaw);

            Vec3 motion = new Vec3(
                    force * (Math.cos(newYaw)*Math.sin(newPitch)),
                    force * Math.sin(newPitch - Math.PI / 2),
                    force * (Math.sin(newYaw)*Math.sin(newPitch)));
            entity.addDeltaMovement(motion);

            updateEntity(entity);
        }

        sendCommandSuccess(source, entitiesToLaunch);

        return entitiesToLaunch.size();
    }

    private static int launchSetMotionX(CommandSourceStack source, Collection<? extends Entity> entitiesToLaunch, float motX) {
        for (Entity entity : entitiesToLaunch) {
            entity.setDeltaMovement(motX, entity.getDeltaMovement().y(), entity.getDeltaMovement().z());

            updateEntity(entity);
        }

        sendCommandSuccess(source, entitiesToLaunch);

        return entitiesToLaunch.size();
    }

    private static int launchSetMotionY(CommandSourceStack source, Collection<? extends Entity> entitiesToLaunch, float motY) {
        for (Entity entity : entitiesToLaunch) {
            entity.setDeltaMovement(entity.getDeltaMovement().x(), motY, entity.getDeltaMovement().z());

            updateEntity(entity);
        }

        sendCommandSuccess(source, entitiesToLaunch);

        return entitiesToLaunch.size();
    }

    private static int launchSetMotionZ(CommandSourceStack source, Collection<? extends Entity> entitiesToLaunch, float motZ) {
        for (Entity entity : entitiesToLaunch) {
            entity.setDeltaMovement(entity.getDeltaMovement().x(), entity.getDeltaMovement().y(), motZ);

            updateEntity(entity);
        }

        sendCommandSuccess(source, entitiesToLaunch);

        return entitiesToLaunch.size();
    }
}