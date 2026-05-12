package com.mod.nexus;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
public class PingInstance{
public Vec3d pos;
public final Entity targetEntity;
public int ticksLeft;
public PingInstance(Vec3d pos, Entity entity){
this.pos = pos;
this.targetEntity = entity;
this.ticksLeft = 100;
 }
}