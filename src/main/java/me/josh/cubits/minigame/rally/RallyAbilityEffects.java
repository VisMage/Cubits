package me.josh.cubits.minigame.rally;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

/** What each family's ability does. Durations of debuffs scale with Dark Magic inside the session. */
final class RallyAbilityEffects {

    private RallyAbilityEffects() {
    }

    static void use(RallySession session, Player player, RallyRacer racer) {
        Location location = player.getLocation();
        Vector forward = location.getDirection().setY(0);

        if (forward.lengthSquared() < 1.0E-4) {
            forward = new Vector(0, 0, 1);
        }

        forward.normalize();

        switch (racer.ability) {
            case RIPTIDE -> {
                boolean inWater = location.getBlock().getType() == Material.WATER || player.isInWater();
                session.boostRacer(racer, inWater ? 1.2D : 0.6D, 40);
                location.getWorld().spawnParticle(Particle.BUBBLE_COLUMN_UP, location, 20, 0.3, 0.5, 0.3, 0.1);
                sound(player, Sound.ITEM_TRIDENT_RIPTIDE_1);
            }
            case SPIKE_MINE -> {
                session.placeTrap(RallyTrap.Kind.SPIKE_MINE, session.behind(player, 2.0D), racer, 400);
                sound(player, Sound.ENTITY_PUFFER_FISH_BLOW_UP);
            }
            case STING_FIELD -> {
                location.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, location.clone().add(0, 1, 0), 40, 2, 0.5, 2, 0);
                sound(player, Sound.ENTITY_BEE_STING);

                for (RallyRacer other : session.racersNear(location, 4.0D, racer)) {
                    session.debuff(racer, other, RallySession.Debuff.SLOW, 40);
                }
            }
            case INK_CLOUD -> {
                location.getWorld().spawnParticle(Particle.SQUID_INK, location.clone().add(0, 1, 0), 40, 1.5, 0.8, 1.5, 0.02);
                sound(player, Sound.ENTITY_SQUID_SQUIRT);

                for (RallyRacer other : session.racersNear(location, 8.0D, racer)) {
                    if (other.place > racer.place) {
                        session.debuff(racer, other, RallySession.Debuff.DARKNESS, 60);
                    }
                }
            }
            case WING_GLIDE -> {
                player.setVelocity(forward.clone().multiply(1.2D).setY(0.5D));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 50, 0, false, false, true));
                sound(player, Sound.ENTITY_ENDER_DRAGON_FLAP);
            }
            case SUPER_HOP -> {
                player.setVelocity(forward.clone().multiply(0.4D).setY(1.1D));
                sound(player, Sound.ENTITY_FROG_LONG_JUMP);
            }
            case POLLEN_RUSH -> {
                session.boostRacer(racer, 0.6D, 40);
                racer.pollenUntilTick = session.getTick() + 40;
                sound(player, Sound.ENTITY_BEE_POLLINATE);
            }
            case GOO_PUDDLE -> {
                session.placeTrap(RallyTrap.Kind.GOO, session.behind(player, 2.0D), racer, 400);
                sound(player, Sound.BLOCK_SLIME_BLOCK_PLACE);
            }
            case BLOCK_WALL -> {
                session.placeWall(player, Material.TUFF_BRICKS);
                sound(player, Sound.BLOCK_STONE_PLACE);
            }
            case VINE_SNARE -> {
                RallyRacer ahead = session.racerAhead(racer);
                Player aheadPlayer = ahead == null ? null : org.bukkit.Bukkit.getPlayer(ahead.uuid);

                if (aheadPlayer == null || !aheadPlayer.getWorld().equals(player.getWorld())
                        || aheadPlayer.getLocation().distanceSquared(location) > 40 * 40) {
                    player.sendActionBar(org.bukkit.ChatColor.GRAY + "Nobody close enough ahead. The vines wilt.");
                    return;
                }

                session.debuff(racer, ahead, RallySession.Debuff.ROOT, 20);
                sound(player, Sound.BLOCK_VINE_PLACE);
            }
            case SHELL_GUARD -> session.giveShield(racer, 200);
            case REGROW -> {
                session.clearDebuffs(racer);
                session.boostRacer(racer, 0.3D, 20);
                location.getWorld().spawnParticle(Particle.HEART, location.clone().add(0, 1.5, 0), 5, 0.4, 0.3, 0.4, 0);
                sound(player, Sound.ENTITY_AXOLOTL_SPLASH);
            }
            case WOOL_BOUNCE -> {
                Location pad = location.clone().add(forward.clone().multiply(3.0D));
                pad.setY(Math.floor(location.getY()));
                session.placeTrap(RallyTrap.Kind.BOUNCE_PAD, pad, racer, 400);
                sound(player, Sound.ENTITY_SHEEP_AMBIENT);
            }
            case PINCH -> {
                sound(player, Sound.ENTITY_GUARDIAN_FLOP);
                Vector side = forward.clone().crossProduct(new Vector(0, 1, 0));

                for (RallyRacer other : session.racersNear(location, 3.0D, racer)) {
                    Player otherPlayer = org.bukkit.Bukkit.getPlayer(other.uuid);

                    if (otherPlayer == null) {
                        continue;
                    }

                    Vector toOther = otherPlayer.getLocation().toVector().subtract(location.toVector());
                    double sign = toOther.dot(side) >= 0 ? 1 : -1;
                    session.push(other, side.clone().multiply(sign).setY(0.2D));
                }
            }
            case FAKE_CRATE -> {
                session.placeTrap(RallyTrap.Kind.FAKE_CRATE, session.behind(player, 2.0D), racer, 600);
                sound(player, Sound.BLOCK_CHEST_CLOSE);
            }
            case FROST_PATCH -> {
                session.placeTrap(RallyTrap.Kind.FROST, session.behind(player, 2.0D), racer, 400);
                sound(player, Sound.BLOCK_GLASS_PLACE);
            }
            case SONIC_PULSE -> {
                location.getWorld().spawnParticle(Particle.SONIC_BOOM, location.clone().add(0, 1, 0), 1);
                sound(player, Sound.ENTITY_WARDEN_SONIC_BOOM);

                for (RallyRacer other : session.racersNear(location, 6.0D, racer)) {
                    Player otherPlayer = org.bukkit.Bukkit.getPlayer(other.uuid);

                    if (otherPlayer == null) {
                        continue;
                    }

                    Vector away = otherPlayer.getLocation().toVector().subtract(location.toVector()).setY(0);

                    if (away.lengthSquared() < 1.0E-4) {
                        away = forward.clone();
                    }

                    session.push(other, away.normalize().multiply(1.2D).setY(0.4D));
                    session.debuff(racer, other, RallySession.Debuff.DARKNESS, 30);
                }
            }
            case REBIRTH_FLAME -> {
                session.boostRacer(racer, 0.6D, 40);
                racer.skipNextRespawnFreeze = true;
                location.getWorld().spawnParticle(Particle.FLAME, location, 30, 0.4, 0.6, 0.4, 0.03);
                sound(player, Sound.ITEM_FIRECHARGE_USE);
            }
            case BLAST -> {
                session.scheduleBlast(racer, 30);
                sound(player, Sound.ENTITY_CREEPER_PRIMED);
            }
            case CUBIT_DASH -> {
                session.boostRacer(racer, 0.5D, 40);
                sound(player, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH);
            }
        }
    }

    private static void sound(Player player, Sound sound) {
        player.getWorld().playSound(player.getLocation(), sound, 1f, 1f);
    }
}
