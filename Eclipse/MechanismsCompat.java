package sol;

import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import me.desht.pneumaticcraft.common.block.entity.tube.PressureTubeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.refractionoptics.create_optics.content.mirror.MirrorBlockEntity;
import net.refractionoptics.create_optics.content.sensor.OpticalSensorBlockEntity;

/**
 * Optional bridge for Create / Create Optics / PneumaticCraft mechanical courts.
 * All modded BlockEntity checks live in Inner classes gated by ModList.
 */
final class MechanismsCompat {
    static boolean loaded() {
        var ml = ModList.get();
        return ml.isLoaded("create") && ml.isLoaded("pneumaticcraft") && ml.isLoaded("create_optics");
    }

    static boolean moving(ServerLevel l, BlockPos q) {
        return ModList.get().isLoaded("create") && CreateBridge.moving(l, q);
    }

    static boolean beam(ServerLevel l, BlockPos q) {
        return ModList.get().isLoaded("create_optics") && OpticsBridge.beam(l, q);
    }

    static float pressure(ServerLevel l, BlockPos q) {
        return ModList.get().isLoaded("pneumaticcraft") ? PneumaticBridge.pressure(l, q) : -1f;
    }

    static int water(ServerLevel l, BlockPos q) {
        return ModList.get().isLoaded("create") ? CreateBridge.water(l, q) : -1;
    }

    static void drain(ServerLevel l, BlockPos b) {
        if (ModList.get().isLoaded("create")) CreateBridge.drain(l, b);
    }

    static void dose(ServerLevel l, BlockPos b, int amount) {
        if (ModList.get().isLoaded("create")) CreateBridge.dose(l, b, amount);
    }

    static void setMotorSpeed(ServerLevel l, BlockPos p, int speed) {
        if (ModList.get().isLoaded("create")) CreateBridge.setMotorSpeed(l, p, speed);
    }

    static void turnMirror(ServerLevel l, BlockPos p, int step) {
        if (ModList.get().isLoaded("create_optics")) OpticsBridge.turnMirror(l, p, step);
    }

    static void setTubePressure(ServerLevel l, BlockPos p, int bars) {
        if (ModList.get().isLoaded("pneumaticcraft")) PneumaticBridge.setTubePressure(l, p, bars);
    }

    static void assembleBearing(ServerLevel l, BlockPos p) {
        if (ModList.get().isLoaded("create")) CreateBridge.assembleBearing(l, p);
    }

    static Float runningBearingAngle(ServerLevel l, BlockPos p) {
        return ModList.get().isLoaded("create") ? CreateBridge.runningBearingAngle(l, p) : null;
    }

    private static final class CreateBridge {
        static boolean moving(ServerLevel l, BlockPos q) {
            return l.getBlockEntity(q) instanceof KineticBlockEntity k && Math.abs(k.getSpeed()) > .01F;
        }

        static int water(ServerLevel l, BlockPos q) {
            if (!(l.getBlockEntity(q) instanceof FluidTankBlockEntity tank)) return -1;
            var f = tank.getTankInventory().getFluid();
            return f.isEmpty() ? 0 : f.getFluid() == Fluids.WATER ? f.getAmount() : -1;
        }

        static void drain(ServerLevel l, BlockPos b) {
            for (int x : new int[]{-1, 1}) {
                if (l.getBlockEntity(b.offset(x, 1, 2)) instanceof FluidTankBlockEntity t) {
                    t.getTankInventory().drain(8000, FluidAction.EXECUTE);
                }
            }
        }

        static void dose(ServerLevel l, BlockPos b, int amount) {
            if (l.getBlockEntity(b.offset(-1, 1, 2)) instanceof FluidTankBlockEntity tank) {
                int existing = water(l, b.offset(-1, 1, 2)) + water(l, b.offset(1, 1, 2));
                if (existing >= 0 && existing < amount) {
                    tank.getTankInventory().fill(new FluidStack(Fluids.WATER, amount - existing), FluidAction.EXECUTE);
                }
            }
        }

        static void setMotorSpeed(ServerLevel l, BlockPos p, int speed) {
            if (l.getBlockEntity(p) instanceof CreativeMotorBlockEntity motor) {
                motor.generatedSpeed.setValue(speed);
            }
        }

        static void assembleBearing(ServerLevel l, BlockPos p) {
            if (l.getBlockEntity(p) instanceof MechanicalBearingBlockEntity bearing && !bearing.isRunning()) {
                bearing.assemble();
            }
        }

        static Float runningBearingAngle(ServerLevel l, BlockPos p) {
            if (!(l.getBlockEntity(p) instanceof MechanicalBearingBlockEntity rotor)
                || !rotor.isRunning() || rotor.getSpeed() == 0) {
                return null;
            }
            return rotor.getInterpolatedAngle(1f);
        }
    }

    private static final class OpticsBridge {
        static boolean beam(ServerLevel l, BlockPos q) {
            return l.getBlockEntity(q) instanceof OpticalSensorBlockEntity s && s.getReceiver().isLit();
        }

        static void turnMirror(ServerLevel l, BlockPos p, int step) {
            if (l.getBlockEntity(p) instanceof MirrorBlockEntity mirror) {
                for (int n = 0; n < 16; n++) {
                    var normal = mirror.getPaneNormal(1f);
                    if (normal.x < -.70 && normal.z > .70) break;
                    mirror.turn(1);
                }
                mirror.turn(step - 2);
            }
        }
    }

    private static final class PneumaticBridge {
        static float pressure(ServerLevel l, BlockPos q) {
            if (l.getBlockEntity(q) instanceof PressureTubeBlockEntity tube && tube.getAirHandler(null) != null) {
                return tube.getAirHandler(null).getPressure();
            }
            return -1f;
        }

        static void setTubePressure(ServerLevel l, BlockPos p, int bars) {
            if (l.getBlockEntity(p) instanceof PressureTubeBlockEntity tube) {
                var a = tube.getAirHandler(null);
                if (a != null) a.addAir(bars * a.getVolume() - a.getAir());
            }
        }
    }
}
