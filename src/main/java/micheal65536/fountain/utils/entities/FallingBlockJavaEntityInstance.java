package micheal65536.fountain.utils.entities;

import org.jetbrains.annotations.NotNull;

public class FallingBlockJavaEntityInstance extends BaseJavaEntityInstanceWithSingleBedrockEntityInstance<FallingBlockBedrockEntityInstance>
{
	public FallingBlockJavaEntityInstance(@NotNull FallingBlockBedrockEntityInstance bedrockEntityInstance)
	{
		super("minecraft:falling_block", bedrockEntityInstance);
	}

	@Override
	protected float getBedrockHeightOffset()
	{
		return 0.49f;
	}
}