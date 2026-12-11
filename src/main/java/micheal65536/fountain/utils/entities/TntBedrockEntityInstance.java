package micheal65536.fountain.utils.entities;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityDataPacket;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;

public class TntBedrockEntityInstance extends BaseBedrockEntityInstance
{
	public int fuse = 80;

	@Override
	protected void getEntityData(@NotNull Map<EntityDataType<?>, ?> entityData)
	{
		super.getEntityData(entityData);
		putEntityData(entityData, EntityDataTypes.FUSE_TIME, this.fuse);
	}

	@Override
	protected void getEntityFlags(@NotNull Set<EntityFlag> entityFlags)
	{
		super.getEntityFlags(entityFlags);
		entityFlags.add(EntityFlag.IGNITED);
	}

	public void sendFuse()
	{
		SetEntityDataPacket setEntityDataPacket = new SetEntityDataPacket();
		setEntityDataPacket.setRuntimeEntityId(this.getInstanceId());
		setEntityDataPacket.getMetadata().putType(EntityDataTypes.FUSE_TIME, this.fuse);
		this.sendBedrockPacket(setEntityDataPacket);
	}
}