package de.bytestore.system.components.system;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.server.streams.DownloadHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;

/**
 * A component that represents a title for a statistics card, incorporating a text label and
 * either an icon or an image. The component organizes its content in a horizontal layout.
 * <p>
 * This class provides constructors for initializing the title with either an icon or an image,
 * as well as methods to update the title text, the icon, or the image dynamically. The layout
 * is designed to align its contents centrally.
 */
public class StatisticsCardTitle extends Composite<HorizontalLayout> {
    private static final Logger log = LoggerFactory.getLogger(StatisticsCardTitle.class);
    private final Span titleText;
    private final HorizontalLayout iconWrapper;
    private Icon titleIcon = new Icon(VaadinIcon.INFO);
    private Image titleImage = new Image();

    /**
     * Constructs a StatisticsCardTitle component that displays an icon and a title within a horizontal layout.
     *
     * @param icon  the icon to be displayed in the title of the statistics card
     * @param title the text to be displayed as the title of the statistics card
     */
    public StatisticsCardTitle(Icon icon, String title) {
        titleIcon = icon;
        titleText = new Span(title);
        iconWrapper = new HorizontalLayout(titleIcon);

        getContent().add(iconWrapper, titleText);
    }

    /**
     * Constructs a StatisticsCardTitle component that displays an image and a title within a horizontal layout.
     *
     * @param icon  the image to be displayed in the title of the statistics card
     * @param title the text to be displayed as the title of the statistics card
     */
    public StatisticsCardTitle(Image icon, String title) {
        titleImage = icon;
        titleText = new Span(title);
        iconWrapper = new HorizontalLayout(titleImage);

        getContent().add(iconWrapper, titleText);
    }

    /**
     * Sets the icon source for the title icon component of the statistics card.
     *
     * @param iconSrc the source URL or path to the icon to be displayed
     */
    public void setIcon(String iconSrc) {
        titleIcon.setIcon(iconSrc);

        clearWrapperAndSet(titleIcon);
    }

    /**
     * Updates the icon displayed in the title component of the statistics card.
     *
     * @param icon the VaadinIcon to be set as the title icon
     */
    public void setIcon(VaadinIcon icon) {
        titleIcon.setIcon(icon);

        clearWrapperAndSet(titleIcon);
    }

    /**
     * Clears the current content of the icon wrapper and sets a new component to it.
     *
     * @param titleIcon the component to be added to the icon wrapper
     */
    private void clearWrapperAndSet(Component titleIcon) {
        iconWrapper.removeAll();
        iconWrapper.add(titleIcon);
    }

    /**
     * Sets the source URL or path for the title image of the statistics card.
     *
     * @param imageSrc the source URL or path to the image to be displayed
     */
    public void setImage(String imageSrc) {
        log.info("Streaming: /META-INF/resources/icons/" + imageSrc);

        // Do to Vaadin 25 limitations (Public images are 403 now).
        titleImage.setSrc(readSvgAsBase64(imageSrc));
        titleImage.setHeight("1.75rem");

        clearWrapperAndSet(titleImage);
    }

    // Workarround because Vaadin DownloadHandler not worked for me :(
    private String readSvgAsBase64(String imageSrc) {
        String path = "/META-INF/resources/icons/" + imageSrc;

        try (InputStream inputStream = getClass().getResourceAsStream(path)) {
            if (inputStream == null) {
                throw new IllegalArgumentException("SVG not found: " + path);
            }

            return "data:image/svg+xml;base64,"
                    + Base64.getEncoder().encodeToString(inputStream.readAllBytes());
        } catch (IOException e) {
            throw new RuntimeException("Could not read SVG: " + path, e);
        }
    }

    /**
     * Initializes and configures the content layout for this component.
     *
     * @return a HorizontalLayout with its alignment set to center
     */
    @Override
    protected HorizontalLayout initContent() {
        HorizontalLayout content = super.initContent();

        iconWrapper.setClassName("statistics-icon-container");

        content.setAlignItems(FlexComponent.Alignment.CENTER);
        content.addClassName("statistics-card-title");

        return content;
    }

    /**
     * Retrieves the title text component of the statistics card.
     *
     * @return a Span component representing the title text
     */
    public Span getTitle() {
        return titleText;
    }

    /**
     * Retrieves the icon displayed in the title of the statistics card.
     *
     * @return the Icon instance representing the title icon
     */
    public Icon getIcon() {
        return titleIcon;
    }

    /**
     * Retrieves the image displayed in the title of the statistics card.
     *
     * @return the Image instance representing the title image, or null if no image is set
     */
    public Image getImage() {
        return titleImage;
    }
}
