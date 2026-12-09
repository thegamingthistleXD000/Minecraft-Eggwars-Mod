package org.eggwars_game.mixin.EndCrystalMixins;

import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.decoration.EndCrystalEntity;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsTeam;
import org.eggwars_game.eggwars_mod.Utils.DataTrackerUtil;
import org.eggwars_game.eggwars_mod.Utils.TeamCrystal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EndCrystalEntity.class)
public abstract class EndCrystalEntityMixin implements TeamCrystal {

    private static final TrackedData<String> TEAM_ID =
            DataTrackerUtil.registerString(EndCrystalEntity.class);

    private static final TrackedData<Integer> BEAM_COLOR =
            DataTrackerUtil.registerInt(EndCrystalEntity.class);

    @Inject(method = "initDataTracker", at = @At("TAIL"))
    private void eggwars$initDataTracker(DataTracker.Builder builder, CallbackInfo ci) {
        builder.add(TEAM_ID, "");
        builder.add(BEAM_COLOR, 0xFFFFFF);
    }


    @Unique
    public void eggwars$setTeam(EggwarsTeam team) {
        EndCrystalEntity self = (EndCrystalEntity) (Object) this;

        if (team == null) {
            self.getDataTracker().set(TEAM_ID, "");
            self.getDataTracker().set(BEAM_COLOR, 0xFFFFFF);
            return;
        }

        self.getDataTracker().set(TEAM_ID, team.getId().toString());
        self.getDataTracker().set(
                BEAM_COLOR,
                team.getColor().getColorValue()
        );
    }

    @Unique
    public String eggwars$getTeamId() {
        return ((EndCrystalEntity) (Object) this)
                .getDataTracker().get(TEAM_ID);
    }

    @Unique
    public int eggwars$getBeamColor() {
        return ((EndCrystalEntity) (Object) this)
                .getDataTracker().get(BEAM_COLOR);
    }



}