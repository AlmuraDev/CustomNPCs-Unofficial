package noppes.npcs.api.wrapper.data;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import noppes.npcs.api.entity.data.IAttributeModifier;
import noppes.npcs.api.entity.data.INpcAttribute;

/** A script view of a 26.3 attribute modifier (an immutable record): setters replace it on its attribute. */
public class AttributeModifierWrapper implements IAttributeModifier {

    private final INpcAttribute parent;
    private AttributeModifier modifer;

    public AttributeModifierWrapper(INpcAttribute attribute, AttributeModifier modiferIn) {
        modifer = modiferIn;
        parent = attribute;
    }

    @Override
    public double getAmount() { return modifer.amount(); }

    @Override
    public String getId() { return modifer.id().toString(); }

    @Override
    public AttributeModifier getMCModifier() { return modifer; }

    @Override
    public String getName() { return modifer.id().getPath(); }

    @Override
    public int getOperation() { return modifer.operation().ordinal(); }

    private IAttributeModifier replace(AttributeModifier newModifier) {
        if (parent != null) {
            parent.getMCAttribute().removeModifier(modifer.id());
            parent.getMCAttribute().addTransientModifier(newModifier);
        }
        modifer = newModifier;
        return this;
    }

    @Override
    public IAttributeModifier setAmount(double amount) {
        return replace(new AttributeModifier(modifer.id(), amount, modifer.operation()));
    }

    @Override
    public IAttributeModifier setName(String name) {
        return replace(new AttributeModifier(AttributeWrapper.modifierId(name), modifer.amount(), modifer.operation()));
    }

    @Override
    public void setOperation(int operation) {
        replace(new AttributeModifier(modifer.id(), modifer.amount(), AttributeWrapper.operation(operation)));
    }

    @Override
    public String toString() {
        return modifer.toString().replace("AttributeModifier", "AttributeModifierWrapper");
    }

}
