package noppes.npcs.blocks.custom;

import noppes.npcs.NBTTags;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import noppes.npcs.api.ICustomElement;
import noppes.npcs.api.INbt;
import noppes.npcs.api.wrapper.NBTWrapper;
import noppes.npcs.fluids.CustomFluid;

import javax.annotation.Nonnull;
import java.util.HashMap;
import java.util.function.Supplier;

// WaterFluid or LavaFluid
public class CustomBlockLiquid extends LiquidBlock implements ICustomElement {

    public static final HashMap<String, net.minecraft.world.level.gamerules.GameRule<Boolean>> gameRules = new HashMap<>();
    protected final @Nonnull CompoundTag nbtData;
    public final @Nonnull Identifier name;

    public CustomBlockLiquid(@Nonnull Identifier nameIn, @Nonnull Supplier<? extends CustomFluid> supplier, @Nonnull BlockBehaviour.Properties property, @Nonnull CompoundTag nbtBlock) {
        super(supplier.get(), property);
        nbtData = nbtBlock;
        name = nameIn;
    }

    @Override
    public String getCustomName() { return nbtData.getStringOr("RegistryName", ""); }

    @Override
    public INbt getCustomNbt() { return new NBTWrapper(nbtData); }

    @Override
    public int getElementType() {
        if (NBTTags.has(nbtData, "BlockType", 1)) { return nbtData.getByteOr("BlockType", (byte) 0); }
        return 1;
    }

    @Override
    public boolean showInCreative() { return !NBTTags.has(nbtData, "ShowInCreative", 1) || nbtData.getBooleanOr("ShowInCreative", false); }

}
