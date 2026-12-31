package net.phantompig.soy.client.texture.variable;

import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.phantompig.soy.SubjectsOfYmir;
import net.phantompig.soy.power.ability.BerserkAbility;
import net.phantompig.soy.power.ability.SoyAbilities;
import net.threetag.palladium.client.dynamictexture.variable.AbstractIntegerTextureVariable;
import net.threetag.palladium.client.dynamictexture.variable.ITextureVariable;
import net.threetag.palladium.client.dynamictexture.variable.ITextureVariableSerializer;
import net.threetag.palladium.documentation.JsonDocumentationBuilder;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.power.ability.AbilityUtil;
import net.threetag.palladium.util.context.DataContext;

import java.util.List;

public class TitanBurnedDecayTextureVariable extends AbstractIntegerTextureVariable {
    public TitanBurnedDecayTextureVariable(List<Pair<Operation, Integer>> operations) {
        super(operations);
    }

    @Override
    public int getNumber(DataContext context) {
        for (AbilityInstance instance : AbilityUtil.getInstances(context.getLivingEntity(), SoyAbilities.BERSERK.get())) {
            if (instance.getProperty(BerserkAbility.TIMER) > -1) return 255;
        }
        return TitanDecayTextureVariable.getDecay(context);
    }

    public static class Serializer implements ITextureVariableSerializer {

        @Override
        public ITextureVariable parse(JsonObject json) {
            return new TitanBurnedDecayTextureVariable(AbstractIntegerTextureVariable.parseOperations(json));
        }

        @Override
        public void addDocumentationFields(JsonDocumentationBuilder builder) {
            builder.setTitle("Titan Burned Decay");
        }

        @Override
        public String getDocumentationDescription() {
            return "Returns the entity's titan decay, on a scale of 0 to 255 to be used for alpha masks. If the titan/corpse is already burned, will return 255.";
        }

        @Override
        public ResourceLocation getId() {
            return SubjectsOfYmir.rsrc("titan_burned_decay");
        }
    }
}
