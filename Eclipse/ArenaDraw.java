package sol; import java.util.*; import net.minecraft.core.*; import net.minecraft.server.level.*; class ArenaDraw extends ArenaPlan {
    private static net.minecraft.world.level.block.state.BlockState stair(
        net.minecraft.world.level.block.Block blk,
        net.minecraft.core.Direction dir,
        net.minecraft.world.level.block.state.properties.Half half
    ) {
        return blk.defaultBlockState()
            .setValue(net.minecraft.world.level.block.StairBlock.FACING, dir)
            .setValue(net.minecraft.world.level.block.StairBlock.HALF, half);
    }

    private static net.minecraft.world.level.block.state.BlockState slab(
        net.minecraft.world.level.block.Block blk,
        net.minecraft.world.level.block.state.properties.SlabType type
    ) {
        return blk.defaultBlockState().setValue(net.minecraft.world.level.block.SlabBlock.TYPE, type);
    }

    void draw(ServerLevel l, BlockPos c) {
        var Blocks = net.minecraft.world.level.block.Blocks.class;
        var air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        var pb = net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        var pbBricks = net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        var crackedPb = net.minecraft.world.level.block.Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        var chiseledPb = net.minecraft.world.level.block.Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
        var obsidian = net.minecraft.world.level.block.Blocks.OBSIDIAN.defaultBlockState();
        var cryingObsidian = net.minecraft.world.level.block.Blocks.CRYING_OBSIDIAN.defaultBlockState();

        var dsTiles = net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES.defaultBlockState();
        var crackedDsTiles = net.minecraft.world.level.block.Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState();
        var dsBricks = net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        var crackedDsBricks = net.minecraft.world.level.block.Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState();
        var cobbledDs = net.minecraft.world.level.block.Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        var tuffBricks = net.minecraft.world.level.block.Blocks.TUFF_BRICKS.defaultBlockState();
        var chiseledTuff = net.minecraft.world.level.block.Blocks.CHISELED_TUFF_BRICKS.defaultBlockState();
        var basalt = net.minecraft.world.level.block.Blocks.POLISHED_BASALT.defaultBlockState();

        var gilded = net.minecraft.world.level.block.Blocks.GILDED_BLACKSTONE.defaultBlockState();
        var redNether = net.minecraft.world.level.block.Blocks.RED_NETHER_BRICKS.defaultBlockState();
        var pbWall = net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState();
        var dsWall = net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState();
        var ironBars = net.minecraft.world.level.block.Blocks.IRON_BARS.defaultBlockState();
        var chain = net.minecraft.world.level.block.Blocks.CHAIN.defaultBlockState();
        var ironTrapdoor = net.minecraft.world.level.block.Blocks.IRON_TRAPDOOR.defaultBlockState();
        var blackGlass = net.minecraft.world.level.block.Blocks.BLACK_STAINED_GLASS_PANE.defaultBlockState();
        var lightningRod = net.minecraft.world.level.block.Blocks.LIGHTNING_ROD.defaultBlockState();

        var coarseDirt = net.minecraft.world.level.block.Blocks.COARSE_DIRT.defaultBlockState();
        var mudBricks = net.minecraft.world.level.block.Blocks.MUD_BRICKS.defaultBlockState();
        var magma = net.minecraft.world.level.block.Blocks.MAGMA_BLOCK.defaultBlockState();
        var froglight = net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT.defaultBlockState();
        var shroomlight = net.minecraft.world.level.block.Blocks.SHROOMLIGHT.defaultBlockState();
        var tintedGlass = net.minecraft.world.level.block.Blocks.TINTED_GLASS.defaultBlockState();
        var soulCampfire = net.minecraft.world.level.block.Blocks.SOUL_CAMPFIRE.defaultBlockState();
        var soulLanternHang = net.minecraft.world.level.block.Blocks.SOUL_LANTERN.defaultBlockState()
            .setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true);
        var soulLantern = net.minecraft.world.level.block.Blocks.SOUL_LANTERN.defaultBlockState();

        var pbStairBlk = net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS;
        var dsStairBlk = net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICK_STAIRS;
        var pbSlabBlk = net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICK_SLAB;
        var dsTileSlabBlk = net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_SLAB;
        var TOP = net.minecraft.world.level.block.state.properties.Half.TOP;
        var BOT = net.minecraft.world.level.block.state.properties.Half.BOTTOM;

        // 1. Clearing, Foundation, Sunken Pit & Raised Ambulatory Ring
        for (int dx = -18; dx <= 18; dx++) {
            for (int dz = -18; dz <= 18; dz++) {
                double r = Math.hypot(dx, dz);
                boolean inNorthApse = Math.abs(dx) <= 8 && dz >= -18 && dz <= -9;
                boolean inSouthApproach = Math.abs(dx) <= 4 && dz >= 14 && dz <= 18;
                if (r > 17.8 && !inNorthApse && !inSouthApproach) continue;

                for (int dy = 1; dy <= 20; dy++) {
                    add(c.offset(dx, dy, dz), air);
                }

                boolean needFoundation = r <= 15.6 || inNorthApse || inSouthApproach;
                if (needFoundation) {
                    for (int dy = -1; dy >= -16; dy--) {
                        BlockPos below = c.offset(dx, dy, dz);
                        
                        var fblk = dy == -1 ? pb : dy >= -4 ? dsBricks : dy >= -8 ? cobbledDs : tuffBricks;
                        foundation(below,fblk,dy==-1);
                    }
                }

                if (r <= 10.5) {
                    int h = Math.abs((dx * 73856093) ^ (dz * 19349663)) % 12;
                    var pit = h < 4 ? dsTiles : h < 7 ? crackedDsTiles : h < 9 ? pbBricks : h == 9 ? coarseDirt : mudBricks;
                    if (r <= 2.1) {
                        pit = obsidian;
                    } else if (r <= 3.1) {
                        pit = gilded;
                    } else if ((dx == 0 || dz == 0) && r <= 9.5) {
                        pit = gilded;
                    }
                    add(c.offset(dx, 0, dz), pit);
                } else if (r <= 15.2) {
                    int h = Math.abs((dx * 83492791) ^ (dz * 297121507)) % 10;
                    var walk = h < 5 ? pbBricks : h < 8 ? dsBricks : crackedPb;
                    add(c.offset(dx, 0, dz), pb);
                    add(c.offset(dx, 1, dz), walk);
                }
            }
        }

        // 4 Recessed Ember Grates at (+-5, 0, +-5)
        for (int gx : new int[]{-5, 5}) {
            for (int gz : new int[]{-5, 5}) {
                for (int ox = -1; ox <= 1; ox++) {
                    for (int oz = -1; oz <= 1; oz++) {
                        if (ox == 0 && oz == 0) {
                            add(c.offset(gx, -2, gz), magma);
                            add(c.offset(gx, -1, gz), froglight);
                            add(c.offset(gx, 0, gz), tintedGlass);
                        } else {
                            add(c.offset(gx + ox, 0, gz + oz), chiseledPb);
                        }
                    }
                }
            }
        }

        // 4 Cardinal inward steps from ambulatory ring (dy=1) down to combat pit (dy=0)
        for (int k = -2; k <= 2; k++) {
            add(c.offset(k, 1, 10), stair(dsStairBlk, net.minecraft.core.Direction.SOUTH, BOT));
            add(c.offset(k, 1, -10), stair(dsStairBlk, net.minecraft.core.Direction.NORTH, BOT));
            add(c.offset(10, 1, k), stair(dsStairBlk, net.minecraft.core.Direction.EAST, BOT));
            add(c.offset(-10, 1, k), stair(dsStairBlk, net.minecraft.core.Direction.WEST, BOT));
        }

        // 2. Recessed Multi-Layer Gothic Colosseum Ring Wall (13.6 <= r <= 15.2, dy=2..8)
        for (int dx = -16; dx <= 16; dx++) {
            for (int dz = -16; dz <= 16; dz++) {
                double r = Math.hypot(dx, dz);
                if (r < 13.6 || r > 15.2) continue;
                boolean gateLane = Math.abs(dx) <= 2 || Math.abs(dz) <= 2;
                if (gateLane) continue;
                if (dz <= -10 && Math.abs(dx) <= 7) continue; // North Apse occupies north arc

                boolean lancet = Math.abs(dx) >= 6 && Math.abs(dz) >= 6 && ((Math.abs(dx) + Math.abs(dz)) % 4 == 0);
                int decayHash = Math.abs((dx * 31) ^ (dz * 97)) % 17;

                for (int dy = 2; dy <= 7; dy++) {
                    if (lancet && dy >= 3 && dy <= 5) {
                        add(c.offset(dx, dy, dz), dy == 4 ? blackGlass : ironBars);
                        continue;
                    }
                    var blk = dy == 2 ? (decayHash == 0 ? obsidian : pb)
                        : dy <= 4 ? (decayHash < 3 ? crackedDsBricks : decayHash < 6 ? tuffBricks : dsBricks)
                        : dy == 5 ? chiseledTuff
                        : dy == 6 ? redNether
                        : pbBricks;
                    add(c.offset(dx, dy, dz), blk);
                }
                // Crenellations at dy=8 with subtle asymmetric decay
                if (((dx + dz) & 1) == 0) {
                    if (decayHash == 1 && dx > 8) {
                        add(c.offset(dx, 8, dz), cryingObsidian);
                    } else if (decayHash != 2) {
                        add(c.offset(dx, 8, dz), pbWall);
                    }
                } else if (decayHash != 3) {
                    add(c.offset(dx, 8, dz), slab(pbSlabBlk, net.minecraft.world.level.block.state.properties.SlabType.BOTTOM));
                }
            }
        }

        // 3. 8 Monumental Outer Buttress Towers + 4 Diagonal Corner Towers + Swooping Flying Buttresses
        int[][] outerPiers = {
            {-6, 16}, {6, 16}, {-6, -16}, {6, -16},
            {16, -6}, {16, 6}, {-16, -6}, {-16, 6},
            {-12, 12}, {12, 12}, {-12, -12}, {12, -12}
        };
        for (int[] p : outerPiers) {
            int px = p[0], pz = p[1];
            for (int dy = -6; dy <= 0; dy++) {
                BlockPos below = c.offset(px, dy, pz);
                
                foundation(below,pb,dy==-6);
            }
            for (int dy = 1; dy <= 11; dy++) {
                var blk = (dy == 6 || dy == 10) ? gilded : dy == 11 ? chiseledPb : (dy % 2 == 0 ? basalt : dsBricks);
                add(c.offset(px, dy, pz), blk);
            }
            add(c.offset(px, 12, pz), pbWall);
            add(c.offset(px, 13, pz), ironBars);
            add(c.offset(px, 14, pz), lightningRod);

            // Swooping flying buttress arch inward toward colosseum ring
            int ix = Integer.compare(0, px);
            int iz = Integer.compare(0, pz);
            if (Math.abs(px) > Math.abs(pz)) iz = 0;
            else if (Math.abs(pz) > Math.abs(px)) ix = 0;
            var inwardDir = ix > 0 ? net.minecraft.core.Direction.EAST
                : ix < 0 ? net.minecraft.core.Direction.WEST
                : iz > 0 ? net.minecraft.core.Direction.SOUTH
                : net.minecraft.core.Direction.NORTH;
            int bx1 = px + ix, bz1 = pz + iz;
            int bx2 = px + ix * 2, bz2 = pz + iz * 2;
            add(c.offset(bx1, 7, bz1), stair(dsStairBlk, inwardDir, BOT));
            add(c.offset(bx1, 6, bz1), slab(dsTileSlabBlk, net.minecraft.world.level.block.state.properties.SlabType.TOP));
            add(c.offset(bx2, 8, bz2), stair(pbStairBlk, inwardDir, BOT));
            add(c.offset(bx1, 5, bz1), chain);
            add(c.offset(bx1, 4, bz1), soulLanternHang);
        }

        // 4. 3 Grand Cardinal Pointed-Arch Gates (South, East, West)
        int[][] gates = {{0, 15, 0, 1}, {15, 0, 1, 0}, {-15, 0, -1, 0}};
        for (int[] g : gates) {
            int gx = g[0], gz = g[1], nx = g[2], nz = g[3];
            int tx = nz, tz = nx; // tangent vector along gate width
            for (int w = -2; w <= 2; w++) {
                int x = gx + tx * w, z = gz + tz * w;
                for (int dy = 2; dy <= 10; dy++) {
                    boolean arch = (Math.abs(w) == 2 && dy >= 7)
                        || (Math.abs(w) == 1 && dy >= 8)
                        || (w == 0 && dy >= 9);
                    if (arch) {
                        var blk = (w == 0 && dy == 9) ? gilded : (Math.abs(w) == 2 && dy <= 8) ? redNether : pbBricks;
                        add(c.offset(x, dy, z), blk);
                    } else if (dy == 6 && Math.abs(w) == 1) {
                        add(c.offset(x, dy, z), ironBars);
                    } else if (dy == 7 && w == 0) {
                        add(c.offset(x, dy, z), ironBars);
                    }
                }
            }
            add(c.offset(gx, 8, gz), chain);
            add(c.offset(gx, 7, gz), soulLanternHang);
            // Flanking gate piers
            for (int side : new int[]{-3, 3}) {
                int sx = gx + tx * side, sz = gz + tz * side;
                for (int dy = 1; dy <= 10; dy++) {
                    add(c.offset(sx, dy, sz), dy == 10 ? chiseledPb : (dy == 5 ? gilded : obsidian));
                }
                add(c.offset(sx, 11, sz), dsWall);
                add(c.offset(sx, 12, sz), soulLantern);
            }
        }

        // South Grand Ceremonial Stairway (dz=15..18, dx=-3..3) + Twin Braziers
        for (int dz = 15; dz <= 18; dz++) {
            int stepY = 16 - dz; // 15->1, 16->0, 17->-1, 18->-2
            for (int dx = -3; dx <= 3; dx++) {
                add(c.offset(dx, stepY, dz), stair(pbStairBlk, net.minecraft.core.Direction.NORTH, BOT));
                for (int fy = stepY - 1; fy >= -6; fy--) {
                    add(c.offset(dx, fy, dz), pbBricks);
                }
            }
        }
        for (int sx : new int[]{-4, 4}) {
            add(c.offset(sx, 1, 16), chiseledPb);
            add(c.offset(sx, 2, 16), soulCampfire);
        }

        // 5. Towering North Eclipse Cathedral Apse & Suspended Solar Eclipse Halo (dz=-8..-17)
        // Tier 1 Dais (dz=-8..-9)
        for (int dx = -5; dx <= 5; dx++) {
            add(c.offset(dx, 1, -7), stair(pbStairBlk, net.minecraft.core.Direction.SOUTH, BOT));
            for (int dz = -9; dz <= -8; dz++) {
                var blk = (Math.abs(dx) <= 1) ? redNether : (Math.abs(dx) == 5) ? gilded : pb;
                add(c.offset(dx, 1, dz), blk);
            }
        }
        // Tier 2 Dais (dz=-10..-14)
        for (int dx = -5; dx <= 5; dx++) {
            add(c.offset(dx, 2, -9), stair(pbStairBlk, net.minecraft.core.Direction.SOUTH, BOT));
            for (int dz = -14; dz <= -10; dz++) {
                var blk = (Math.abs(dx) <= 1) ? redNether : (Math.abs(dx) == 5 || dz == -14) ? gilded : pb;
                add(c.offset(dx, 1, dz), pbBricks);
                add(c.offset(dx, 2, dz), blk);
            }
        }
        // Twin Obsidian Cathedral Spires at (+-6, 2..16, -15)
        for (int sx : new int[]{-6, 6}) {
            for (int dy = 2; dy <= 16; dy++) {
                var blk = (dy == 6 || dy == 11 || dy == 15) ? gilded : (dy % 3 == 0) ? cryingObsidian : obsidian;
                add(c.offset(sx, dy, -15), blk);
                add(c.offset(sx, dy, -14), dy <= 12 ? basalt : air);
            }
            add(c.offset(sx, 17, -15), lightningRod);
        }
        // Apse Backdrop Wall & Pointed Gothic Arch (dx=-5..5, dz=-16..-15, dy=2..17)
        for (int dx = -5; dx <= 5; dx++) {
            int archTop = 16 - Math.abs(dx) / 2;
            for (int dy = 2; dy <= archTop; dy++) {
                boolean banner = Math.abs(dx) == 4 && dy >= 4 && dy <= 11;
                var back = banner ? redNether : (dy <= 4 ? pbBricks : (Math.abs(dx) + dy) % 3 == 0 ? cryingObsidian : obsidian);
                add(c.offset(dx, dy, -16), back);
                if (dy == archTop || Math.abs(dx) == 5) {
                    add(c.offset(dx, dy, -15), dy == archTop ? gilded : dsBricks);
                }
            }
        }
        // Suspended Solar Eclipse Halo at (0, 11, -15)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = 8; dy <= 14; dy++) {
                int d2 = dx * dx + (dy - 11) * (dy - 11);
                if (d2 <= 2) {
                    add(c.offset(dx, dy, -15), d2 == 0 ? obsidian : cryingObsidian);
                } else if (d2 <= 11) {
                    var ring = ((dx + dy) & 1) == 0 ? froglight : (Math.abs(dx) == 3 || Math.abs(dy - 11) == 3) ? gilded : shroomlight;
                    add(c.offset(dx, dy, -15), ring);
                }
            }
        }
        add(c.offset(0, 16, -15), chiseledPb);
        add(c.offset(0, 17, -15), pbWall);
        add(c.offset(0, 18, -15), lightningRod);

        // Training & Forge Props on North Dais
        add(c.offset(-4, 3, -11), net.minecraft.world.level.block.Blocks.ANVIL.defaultBlockState());
        add(c.offset(4, 3, -11), net.minecraft.world.level.block.Blocks.GRINDSTONE.defaultBlockState());
        add(c.offset(-4, 3, -13), net.minecraft.world.level.block.Blocks.SMITHING_TABLE.defaultBlockState());
        add(c.offset(4, 3, -13), net.minecraft.world.level.block.Blocks.LECTERN.defaultBlockState());

        // 8 Inner Ambulatory Soul-Fire Braziers
        int[][] braziers = {
            {-8, 8}, {8, 8}, {-8, -8}, {8, -8},
            {-11, 4}, {-11, -4}, {11, 4}, {11, -4}
        };
        for (int[] b : braziers) {
            int bx = b[0], bz = b[1];
            add(c.offset(bx, 2, bz), chiseledPb);
            add(c.offset(bx, 3, bz), soulCampfire);
            add(c.offset(bx, 1, bz), ironTrapdoor);
        }

}}