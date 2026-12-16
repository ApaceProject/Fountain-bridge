package micheal65536.fountain.utils.entities;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class SkeletonBedrockEntityInstance extends MobBedrockEntityInstance
{
	@Override
	protected void getEntityData(@NotNull Map<EntityDataType<?>, ?> entityData)
	{
		super.getEntityData(entityData);
		// the client raises the bow (query.has_target) while this is not zero
		putEntityData(entityData, EntityDataTypes.TARGET_EID, this.aggressive ? this.getInstanceId() : 0L);
	}
}
