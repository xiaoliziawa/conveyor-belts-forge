package uk.co.cablepost.conveyorbelts.blockItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

public class ConveyorBeltBockItem extends BlockItem {
    public ConveyorBeltBockItem(Block block, Properties properties) {
        super(block, properties.useBlockDescriptionPrefix());
    }
}
