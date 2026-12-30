package cl.permadepana.nidavellir;

import cl.permadepana.PermaDePana;
import java.util.Comparator;
import java.util.Optional;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** Portal entre el Overworld y Nidavellir: marco de ladrillos de pizarra profunda que se activa con un lingote de oro. */
public class PortalNidavellir extends Block implements Portal {
	public static final EnumProperty<Direction.Axis> EJE = BlockStateProperties.HORIZONTAL_AXIS;
	public static final Block MARCO = Blocks.DEEPSLATE_BRICKS;
	private static final java.util.Map<Direction.Axis, VoxelShape> FORMAS = Shapes.rotateHorizontalAxis(Block.column(4.0, 16.0, 0.0, 16.0));
	private static final int TICKS_PARA_VIAJAR = 80;
	private static final int RADIO_DE_BUSQUEDA = 48;
	private static final int ALTURA_DE_LLEGADA = 80;

	private static final ResourceKey<Block> CLAVE = ResourceKey.create(Registries.BLOCK, PermaDePana.id("portal_nidavellir"));
	private static final ResourceKey<PoiType> CLAVE_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, PermaDePana.id("portal_nidavellir"));
	public static final PortalNidavellir BLOQUE = Registry.register(BuiltInRegistries.BLOCK, CLAVE, new PortalNidavellir(BlockBehaviour.Properties.of()
		.noCollision().strength(-1.0F).sound(BlockSoundSets.GLASS).lightLevel(estado -> 11).pushReaction(PushReaction.IMMOVEABLE).noLootTable().setId(CLAVE)));

	private PortalNidavellir(BlockBehaviour.Properties propiedades) {
		super(propiedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(EJE, Direction.Axis.X));
	}

	static void registrar() {
		PoiTypes.register(CLAVE_POI, java.util.Set.copyOf(BLOQUE.getStateDefinition().getPossibleStates()), 0, 1);
		UseBlockCallback.EVENT.register((jugador, mundo, mano, golpe) -> {
			ItemStack enMano = jugador.getItemInHand(mano);
			if (jugador.isSpectator() || !enMano.is(Items.GOLD_INGOT) || !mundo.getBlockState(golpe.getBlockPos()).is(MARCO)
				|| mundo.dimension() != Level.OVERWORLD && mundo.dimension() != Nidavellir.DIMENSION) {
				return InteractionResult.PASS;
			}
			BlockPos dentro = golpe.getBlockPos().relative(golpe.getDirection());
			Optional<Marco> marco = Marco.buscarVacio(mundo, dentro);
			if (marco.isEmpty()) {
				return InteractionResult.PASS;
			}
			if (mundo instanceof ServerLevel servidor) {
				marco.get().llenar(servidor);
				enMano.consume(1, jugador);
				servidor.playSound(null, dentro, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 1.0F, 0.7F);
			}
			return InteractionResult.SUCCESS;
		});
	}

	@Override
	protected VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return FORMAS.get(estado.getValue(EJE));
	}

	@Override
	protected BlockState updateShape(BlockState estado, LevelReader mundo, ScheduledTickAccess ticks, BlockPos pos, Direction lado, BlockPos posVecino, BlockState vecino, RandomSource azar) {
		boolean otroEje = lado.getAxis().isHorizontal() && lado.getAxis() != estado.getValue(EJE);
		if (!otroEje && !vecino.is(this) && !Marco.buscar(mundo, pos, estado.getValue(EJE)).filter(m -> m.completo(mundo)).isPresent()) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(estado, mundo, ticks, pos, lado, posVecino, vecino, azar);
	}

	@Override
	protected void entityInside(BlockState estado, Level mundo, BlockPos pos, Entity entidad, InsideBlockEffectApplier efectos, boolean preciso) {
		if (entidad.canUsePortal(false)) {
			entidad.setAsInsidePortal(this, pos);
		}
	}

	@Override
	public int getPortalTransitionTime(ServerLevel mundo, Entity entidad) {
		return entidad instanceof Player jugador && !jugador.getAbilities().invulnerable ? TICKS_PARA_VIAJAR : 0;
	}

	@Override
	public Portal.Transition getLocalTransition() {
		return Portal.Transition.CONFUSION;
	}

	@Override
	public @Nullable TeleportTransition getPortalDestination(ServerLevel origen, Entity entidad, BlockPos entrada) {
		ServerLevel destino = origen.getServer().getLevel(origen.dimension() == Nidavellir.DIMENSION ? Level.OVERWORLD : Nidavellir.DIMENSION);
		if (destino == null) {
			return null;
		}
		BlockPos cerca = destino.getWorldBorder().clampToBounds(entidad.getX(), entidad.getY(), entidad.getZ());
		if (destino.dimension() == Nidavellir.DIMENSION) {
			// A media altura, para no llegar a la orilla del mar de lava.
			cerca = cerca.atY(ALTURA_DE_LLEGADA);
		}
		Direction.Axis eje = origen.getBlockState(entrada).getOptionalValue(EJE).orElse(Direction.Axis.X);
		Marco salida = buscarPortal(destino, cerca).orElse(null);
		if (salida == null) {
			if (entidad.isSpectator()) {
				return null;
			}
			salida = CreadorDePortales.crear(destino, cerca, eje);
		}
		float giro = salida.eje() == eje ? 0.0F : 90.0F;
		return new TeleportTransition(destino, salida.pies(), Vec3.ZERO, giro, 0.0F, Relative.union(Relative.DELTA, Relative.ROTATION),
			TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET));
	}

	private static Optional<Marco> buscarPortal(ServerLevel mundo, BlockPos cerca) {
		PoiManager puntos = mundo.getPoiManager();
		puntos.ensureLoadedAndValid(mundo, cerca, RADIO_DE_BUSQUEDA);
		return puntos.getInSquare(tipo -> tipo.is(CLAVE_POI), cerca, RADIO_DE_BUSQUEDA, PoiManager.Occupancy.ANY)
			.map(PoiRecord::getPos)
			.filter(pos -> mundo.getWorldBorder().isWithinBounds(pos) && mundo.getBlockState(pos).is(BLOQUE))
			.sorted(Comparator.<BlockPos>comparingDouble(pos -> pos.distSqr(cerca)).thenComparingInt(BlockPos::getY))
			.flatMap(pos -> Marco.buscar(mundo, pos, mundo.getBlockState(pos).getValue(EJE)).stream())
			.findFirst();
	}

	@Override
	public void animateTick(BlockState estado, Level mundo, BlockPos pos, RandomSource azar) {
		if (azar.nextInt(100) == 0) {
			mundo.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS, 0.5F, 0.6F, false);
		}
		if (azar.nextInt(3) == 0) {
			mundo.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + azar.nextDouble(), pos.getY() + azar.nextDouble(), pos.getZ() + azar.nextDouble(),
				(azar.nextDouble() - 0.5) * 0.04, 0.02, (azar.nextDouble() - 0.5) * 0.04);
		}
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader mundo, BlockPos pos, BlockState estado, boolean conDatos) {
		return ItemStack.EMPTY;
	}

	@Override
	protected BlockState rotate(BlockState estado, Rotation giro) {
		boolean cambia = giro == Rotation.CLOCKWISE_90 || giro == Rotation.COUNTERCLOCKWISE_90;
		return cambia ? estado.setValue(EJE, estado.getValue(EJE) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X) : estado;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> constructor) {
		constructor.add(EJE);
	}
}
