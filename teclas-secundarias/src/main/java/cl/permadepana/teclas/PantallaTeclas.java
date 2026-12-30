package cl.permadepana.teclas;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Arrays;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;

/** Lista de todas las acciones con su tecla principal y un botón para asignar la secundaria. */
public class PantallaTeclas extends OptionsSubScreen {
	private static final Component TITULO = Component.literal("Teclas secundarias");
	private static final Component SIN_ASIGNAR = Component.literal("—").withStyle(ChatFormatting.DARK_GRAY);

	@Nullable KeyMapping seleccionada;
	private Lista lista;
	private Button botonBorrarTodas;

	public PantallaTeclas(Screen anterior, Options opciones) {
		super(anterior, opciones, TITULO);
	}

	@Override
	protected void addContents() {
		this.lista = this.layout.addToContents(new Lista(this.minecraft));
	}

	@Override
	protected void addOptions() {
	}

	@Override
	protected void addFooter() {
		this.botonBorrarTodas = Button.builder(Component.literal("Borrar todas"), boton -> {
			TeclasSecundarias.borrarTodas();
			this.lista.refrescar();
		}).build();
		LinearLayout botones = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
		botones.addChild(this.botonBorrarTodas);
		botones.addChild(Button.builder(CommonComponents.GUI_DONE, boton -> this.onClose()).build());
	}

	@Override
	protected void repositionElements() {
		this.layout.arrangeElements();
		this.lista.updateSize(this.width, this.layout);
	}

	private void asignar(InputConstants.Key tecla) {
		if (this.seleccionada != null) {
			TeclasSecundarias.asignar(this.seleccionada, tecla);
			this.seleccionada = null;
			this.lista.refrescar();
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent evento, boolean dobleClic) {
		if (this.seleccionada != null) {
			asignar(InputConstants.Type.MOUSE.getOrCreate(evento.button()));
			return true;
		}
		return super.mouseClicked(evento, dobleClic);
	}

	@Override
	public boolean keyPressed(KeyEvent evento) {
		if (this.seleccionada != null) {
			// Escape deja la acción sin tecla secundaria.
			asignar(evento.isEscape() ? InputConstants.UNKNOWN : InputConstants.getKey(evento));
			return true;
		}
		return super.keyPressed(evento);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graficos, int mouseX, int mouseY, float a) {
		super.extractRenderState(graficos, mouseX, mouseY, a);
		this.botonBorrarTodas.active = TeclasSecundarias.hayAlguna();
	}

	class Lista extends ContainerObjectSelectionList<Lista.Entrada> {
		Lista(Minecraft minecraft) {
			super(minecraft, PantallaTeclas.this.width, PantallaTeclas.this.layout.getContentHeight(), PantallaTeclas.this.layout.getHeaderHeight(), 20);
			KeyMapping[] acciones = minecraft.options.keyMappings.clone();
			Arrays.sort(acciones);
			KeyMapping.Category anterior = null;
			for (KeyMapping accion : acciones) {
				if (accion.getCategory() != anterior) {
					anterior = accion.getCategory();
					this.addEntry(new Categoria(anterior));
				}
				this.addEntry(new Accion(accion));
			}
		}

		void refrescar() {
			this.children().forEach(Entrada::refrescar);
		}

		@Override
		public int getRowWidth() {
			return 400;
		}

		abstract static class Entrada extends ContainerObjectSelectionList.Entry<Entrada> {
			abstract void refrescar();
		}

		class Categoria extends Entrada {
			private final FocusableTextWidget nombre;

			Categoria(KeyMapping.Category categoria) {
				this.nombre = FocusableTextWidget.builder(categoria.label(), Lista.this.minecraft.font)
					.alwaysShowBorder(false)
					.backgroundFill(FocusableTextWidget.BackgroundFill.ON_FOCUS)
					.build();
			}

			@Override
			public void extractContent(GuiGraphicsExtractor graficos, int mouseX, int mouseY, boolean encima, float a) {
				this.nombre.setPosition(Lista.this.width / 2 - this.nombre.getWidth() / 2, this.getContentBottom() - this.nombre.getHeight());
				this.nombre.extractRenderState(graficos, mouseX, mouseY, a);
			}

			@Override
			public List<? extends GuiEventListener> children() {
				return List.of(this.nombre);
			}

			@Override
			public List<? extends NarratableEntry> narratables() {
				return List.of(this.nombre);
			}

			@Override
			void refrescar() {
			}
		}

		class Accion extends Entrada {
			private final KeyMapping accion;
			private final Component nombre;
			private final Button botonTecla;
			private final Button botonBorrar;

			Accion(KeyMapping accion) {
				this.accion = accion;
				this.nombre = Component.translatable(accion.getName());
				this.botonTecla = Button.builder(this.nombre, boton -> {
					PantallaTeclas.this.seleccionada = accion;
					Lista.this.refrescar();
				}).bounds(0, 0, 90, 20).build();
				this.botonBorrar = Button.builder(Component.literal("✕"), boton -> {
					TeclasSecundarias.asignar(accion, InputConstants.UNKNOWN);
					Lista.this.refrescar();
				}).bounds(0, 0, 20, 20).tooltip(Tooltip.create(Component.literal("Quitar la tecla secundaria"))).build();
				this.refrescar();
			}

			@Override
			public void extractContent(GuiGraphicsExtractor graficos, int mouseX, int mouseY, boolean encima, float a) {
				int y = this.getContentY() - 2;
				int xBorrar = Lista.this.scrollBarX() - this.botonBorrar.getWidth() - 10;
				this.botonBorrar.setPosition(xBorrar, y);
				this.botonBorrar.extractRenderState(graficos, mouseX, mouseY, a);
				int xTecla = xBorrar - 5 - this.botonTecla.getWidth();
				this.botonTecla.setPosition(xTecla, y);
				this.botonTecla.extractRenderState(graficos, mouseX, mouseY, a);

				var fuente = Lista.this.minecraft.font;
				int yTexto = this.getContentYMiddle() - 9 / 2;
				graficos.text(fuente, this.nombre, this.getContentX(), yTexto, -1);
				// Tecla principal en gris, a la izquierda del botón de la secundaria.
				Component principal = this.accion.getTranslatedKeyMessage();
				int anchoPrincipal = fuente.width(principal);
				graficos.text(fuente, principal, xTecla - 8 - anchoPrincipal, yTexto, 0xFFA0A0A0);
			}

			@Override
			public List<? extends GuiEventListener> children() {
				return ImmutableList.of(this.botonTecla, this.botonBorrar);
			}

			@Override
			public List<? extends NarratableEntry> narratables() {
				return ImmutableList.of(this.botonTecla, this.botonBorrar);
			}

			@Override
			void refrescar() {
				InputConstants.Key secundaria = TeclasSecundarias.secundaria(this.accion);
				Component texto = secundaria == null ? SIN_ASIGNAR : secundaria.getDisplayName();
				this.botonBorrar.active = secundaria != null;
				this.botonTecla.setTooltip(null);

				if (secundaria != null) {
					// Avisa si esa tecla ya es la principal o la secundaria de otra acción.
					MutableComponent otras = Component.empty();
					boolean choca = false;
					for (KeyMapping otra : Lista.this.minecraft.options.keyMappings) {
						if (otra != this.accion && (otra.matches(secundaria) || secundaria.equals(TeclasSecundarias.secundaria(otra)))) {
							if (choca) {
								otras.append(", ");
							}
							choca = true;
							otras.append(Component.translatable(otra.getName()));
						}
					}
					if (choca) {
						texto = Component.literal("[ ").append(texto.copy().withStyle(ChatFormatting.WHITE)).append(" ]").withStyle(ChatFormatting.YELLOW);
						this.botonTecla.setTooltip(Tooltip.create(Component.literal("También la usa: ").append(otras)));
					}
				}

				if (PantallaTeclas.this.seleccionada == this.accion) {
					texto = Component.literal("> ").append(texto.copy().withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE)).append(" <").withStyle(ChatFormatting.YELLOW);
				}
				this.botonTecla.setMessage(texto);
			}
		}
	}
}
