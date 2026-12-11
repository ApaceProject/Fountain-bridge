package micheal65536.fountain.utils.entities;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.jetbrains.annotations.NotNull;

import micheal65536.fountain.utils.GenoaEntityData;

import java.util.Map;
import java.util.Set;

public class MobBedrockEntityInstance extends LivingBedrockEntityInstance
{
	public boolean ai = true;
	public boolean aggressive = false;

	public float threatDistance = -1.0f;
	public boolean threatOnlyWhenAggressive = false;

	@Override
	protected void getEntityData(@NotNull Map<EntityDataType<?>, ?> entityData)
	{
		super.getEntityData(entityData);
		if (this.threatDistance > 0.0f)
		{
			putEntityData(entityData, GenoaEntityData.THREAT_DISTANCE, this.threatOnlyWhenAggressive && !this.aggressive ? -1.0f : this.threatDistance);
		}
	}

	@Override
	protected void getEntityFlags(@NotNull Set<EntityFlag> entityFlags)
	{
		super.getEntityFlags(entityFlags);
		if (!this.ai)
		{
			entityFlags.add(EntityFlag.NO_AI);
		}
		if (this.aggressive)
		{
			entityFlags.add(GenoaEntityData.AGGRESSIVE_INDICATOR);
		}
	}
}