package noppes.npcs.api.wrapper.data;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import noppes.npcs.CustomNpcs;
import noppes.npcs.api.entity.data.IAttributeModifier;
import noppes.npcs.api.entity.data.INpcAttribute;
import noppes.npcs.util.ValueUtil;

/**
 * A script view of an entity attribute. 26.3 attribute modifiers are records named by an Identifier: a script
 * modifier "name" is the path of a customnpcs: id, and changing a modifier replaces it.
 */
public class AttributeWrapper implements INpcAttribute {

    private final AttributeInstance attribute;
    private boolean custom;

    /** A script-made attribute: not registered, so it lives only on this entity and isn't synced to clients. */
    public AttributeWrapper(LivingEntity entity, String name, double baseValue, double minValue, double maxValue) {
        minValue = ValueUtil.min(minValue, maxValue);
        maxValue = ValueUtil.max(minValue, maxValue);
        RangedAttribute rangedAttribute = new RangedAttribute(name, ValueUtil.correctDouble(baseValue, minValue, maxValue), minValue, maxValue);
        attribute = new AttributeInstance(Holder.direct(rangedAttribute), instance -> { });
        attribute.setBaseValue(rangedAttribute.getDefaultValue());
        custom = true;
    }

    public AttributeWrapper(AttributeInstance mcAttribute) {
        attribute = mcAttribute;
        custom = !(mcAttribute.getAttribute() instanceof Holder.Reference<Attribute>);
    }

    public static Identifier modifierId(String name) {
        Identifier id = Identifier.tryParse(name);
        if (id != null && name.contains(":")) { return id; }
        return Identifier.fromNamespaceAndPath(CustomNpcs.MODID, name.toLowerCase().replaceAll("[^a-z0-9/._-]", "_"));
    }

    public static AttributeModifier.Operation operation(int operation) {
        if (operation < 0) { operation *= -1; }
        return AttributeModifier.Operation.values()[operation % AttributeModifier.Operation.values().length];
    }

    @Override
    public IAttributeModifier addModifier(IAttributeModifier modifier) {
        if (hasModifier(modifier)) { return null; }
        attribute.addTransientModifier(modifier.getMCModifier());
        return getModifier(modifier.getId());
    }

    @Override
    public IAttributeModifier addModifier(String modifierName, double amount, int operation) {
        if (modifierName == null || modifierName.isEmpty() || hasModifier(modifierName)) { return null; }
        AttributeModifier modifier = new AttributeModifier(modifierId(modifierName), amount, operation(operation));
        attribute.addTransientModifier(modifier);
        return getModifier(modifierName);
    }

    @Override
    public double getBaseValue() { return attribute.getBaseValue(); }

    @Override
    public double getMaxValue() {
        if (attribute.getAttribute().value() instanceof RangedAttribute attr) { return attr.getMaxValue(); }
        return 0.0d;
    }

    @Override
    public AttributeInstance getMCAttribute() { return attribute; }

    @Override
    public Holder<Attribute> getMCBaseAttribute() { return attribute == null ? null : attribute.getAttribute(); }

    @Override
    public double getMinValue() {
        if (attribute.getAttribute().value() instanceof RangedAttribute attr) { return attr.getMinValue(); }
        return 0.0d;
    }

    private AttributeModifier find(String idOrName) {
        if (idOrName == null || idOrName.isEmpty()) { return null; }
        AttributeModifier modifier = attribute.getModifier(modifierId(idOrName));
        if (modifier != null) { return modifier; }
        for (AttributeModifier am : attribute.getModifiers()) {
            if (am.id().toString().equals(idOrName) || am.id().getPath().equals(idOrName)) { return am; }
        }
        return null;
    }

    @Override
    public IAttributeModifier getModifier(String uuidOrName) {
        AttributeModifier modifier = find(uuidOrName);
        return modifier == null ? null : new AttributeModifierWrapper(this, modifier);
    }

    @Override
    public IAttributeModifier[] getModifiers() {
        Collection<AttributeModifier> col = attribute.getModifiers();
        IAttributeModifier[] modifiers = new IAttributeModifier[col.size()];
        int i = 0;
        for (AttributeModifier am : col) { modifiers[i++] = new AttributeModifierWrapper(this, am); }
        return modifiers;
    }

    @Override
    public IAttributeModifier[] getModifiersByOperation(int operation) {
        AttributeModifier.Operation op = operation(operation);
        List<IAttributeModifier> modifiers = new ArrayList<>();
        for (AttributeModifier am : attribute.getModifiers()) {
            if (am.operation() == op) { modifiers.add(new AttributeModifierWrapper(this, am)); }
        }
        return modifiers.toArray(new IAttributeModifier[0]);
    }

    @Override
    public String getName() { return attribute.getAttribute().value().getDescriptionId(); }

    @Override
    public double getTotalValue() { return attribute.getValue(); }

    @Override
    public boolean hasModifier(IAttributeModifier modifier) {
        return modifier != null && attribute.hasModifier(modifier.getMCModifier().id());
    }

    @Override
    public boolean hasModifier(String uuidOrName) { return find(uuidOrName) != null; }

    @Override
    public boolean isCustom() { return custom; }

    @Override
    public void removeAllModifiers() { attribute.removeModifiers(); }

    @Override
    public boolean removeModifier(IAttributeModifier modifier) {
        return modifier != null && attribute.removeModifier(modifier.getMCModifier().id());
    }

    @Override
    public boolean removeModifier(String uuid) { return removeModifier(getModifier(uuid)); }

    @Override
    public void setBaseValue(double baseValue) { attribute.setBaseValue(baseValue); }

    @Override
    public void setMaxValue(double maxValue) {
        if (attribute.getAttribute().value() instanceof RangedAttribute attr) {
            double minValue = ValueUtil.min(attr.getMinValue(), maxValue);
            attr.minValue = minValue;
            attr.maxValue = ValueUtil.max(minValue, maxValue);
        }
    }

    @Override
    public void setMinValue(double minValue) {
        if (attribute.getAttribute().value() instanceof RangedAttribute attr) {
            double maxValue = attr.getMaxValue();
            attr.minValue = ValueUtil.min(minValue, maxValue);
            attr.maxValue = ValueUtil.max(minValue, maxValue);
        }
    }

    public void setCustom(boolean bo) { custom = bo; }

}
