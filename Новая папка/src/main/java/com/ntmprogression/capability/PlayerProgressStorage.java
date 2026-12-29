package com.ntmprogression.capability;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;

import javax.annotation.Nullable;

public class PlayerProgressStorage implements Capability.IStorage<IPlayerProgress> {
    @Nullable
    @Override
    public NBTBase writeNBT(Capability<IPlayerProgress> capability, IPlayerProgress instance, EnumFacing side) {
        return instance.serializeNBT();
    }

    @Override
    public void readNBT(Capability<IPlayerProgress> capability, IPlayerProgress instance, EnumFacing side, NBTBase nbt) {
        if (nbt instanceof NBTTagCompound) {
            instance.deserializeNBT((NBTTagCompound) nbt);
        }
    }
}
