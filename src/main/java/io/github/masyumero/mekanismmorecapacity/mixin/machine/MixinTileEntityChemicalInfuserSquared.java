package io.github.masyumero.mekanismmorecapacity.mixin.machine;

import com.bawnorton.mixinsquared.TargetHandler;
import io.github.masyumero.mekanismmorecapacity.common.config.MMCConfig;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.chemical.ChemicalTankBuilder;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import mekanism.api.chemical.gas.Gas;
import mekanism.api.chemical.gas.IGasTank;
import mekanism.common.tile.machine.TileEntityChemicalInfuser;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Predicate;

@Mixin(value = TileEntityChemicalInfuser.class, remap = false, priority = 1500)
public class MixinTileEntityChemicalInfuserSquared {

    @TargetHandler(mixin = "fixdol.mekanismelements.mixin.MixinTileEntityChemicalInfuser",name = "getInitialGasTanksRedirect")
    @ModifyArg(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lmekanism/api/chemical/ChemicalTankBuilder;output(JLmekanism/api/IContentsListener;)Lmekanism/api/chemical/IChemicalTank;"))
    private long outputModifyArg(final long c){
        return MMCConfig.MEK_MACHINE_CONFIG.ChemicalInfuserOutput.get();
    }

    @TargetHandler(mixin = "fixdol.mekanismelements.mixin.MixinTileEntityChemicalInfuser",name = "getInitialGasTanksRedirect")
    @Redirect(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lmekanism/common/tile/machine/TileEntityChemicalInfuser;mekanismelements$input(Ljava/util/function/Predicate;Lmekanism/common/tile/machine/TileEntityChemicalInfuser;Lmekanism/api/IContentsListener;)Lmekanism/api/chemical/gas/IGasTank;", ordinal = 0))
    private IGasTank leftInputRedirect(final Predicate<Gas> insert, final TileEntityChemicalInfuser infuser, final IContentsListener listener) {
        return mmc$input(MMCConfig.MEK_MACHINE_CONFIG.ChemicalInfuserLeftInput.get(), insert, infuser, listener);
    }

    @Unique
    private static IGasTank mmc$input(final long capacity, final Predicate<Gas> insert, final TileEntityChemicalInfuser infuser, final IContentsListener listener) {
        return ChemicalTankBuilder.GAS.create(capacity,
                (Gas gas, AutomationType automationType) -> automationType != AutomationType.EXTERNAL,
                (Gas gas, AutomationType automationType) -> insert.test(gas),
                gas -> infuser.containsRecipe(gas),
                ChemicalAttributeValidator.ALWAYS_ALLOW,
                listener);
    }

    @TargetHandler(mixin = "fixdol.mekanismelements.mixin.MixinTileEntityChemicalInfuser",name = "getInitialGasTanksRedirect")
    @Redirect(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lmekanism/common/tile/machine/TileEntityChemicalInfuser;mekanismelements$input(Ljava/util/function/Predicate;Lmekanism/common/tile/machine/TileEntityChemicalInfuser;Lmekanism/api/IContentsListener;)Lmekanism/api/chemical/gas/IGasTank;", ordinal = 1))
    private IGasTank rightInputRedirect(final Predicate<Gas> insert, final TileEntityChemicalInfuser infuser, final IContentsListener listener) {
        return mmc$input(MMCConfig.MEK_MACHINE_CONFIG.ChemicalInfuserRightInput.get(), insert, infuser, listener);
    }
}
