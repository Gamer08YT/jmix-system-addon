package de.bytestore.system.components.system;

import io.jmix.flowui.xml.layout.loader.AbstractComponentLoader;

/**
 * The {@code StatisticsCardLoader} class is responsible for loading and configuring instances
 * of the {@link StatisticsCard} component. It extends {@link AbstractComponentLoader}
 * to leverage a generic mechanism for creating and initializing components from XML definitions.
 *
 * This class provides methods for creating a new instance of {@code StatisticsCard}, setting its
 * attributes, and loading its state based on the XML configuration provided during runtime.
 */
public class StatisticsCardLoader extends AbstractComponentLoader<StatisticsCard> {
    /**
     * Creates and returns a new instance of {@link StatisticsCard}.
     *
     * The method utilizes a factory mechanism to instantiate the {@link StatisticsCard}
     * component, ensuring it is properly initialized and ready for further configuration
     * or usage within the application.
     *
     * @return a new instance of {@link StatisticsCard}
     */
    @Override
    protected StatisticsCard createComponent() {
        return factory.create(StatisticsCard.class);
    }

    /**
     * Loads component attributes and configuration values for the {@link StatisticsCard}.
     *
     * This method is responsible for:
     * - Loading and setting the minimum value of the progress bar using {@code setMin}.
     * - Loading and setting the maximum value of the progress bar using {@code setMax}.
     * - Loading and setting the title text of the statistics card using {@code setTitle}.
     * - Loading and setting the icon of the statistics card title using {@code setIcon}.
     * - Loading and setting the image displayed in the title of the statistics card using {@code setImage}.
     * - Delegating the loading of size attributes to the associated component loader.
     *
     * Attributes are retrieved from the XML element and applied to the target {@code StatisticsCard}.
     */
    @Override
    public void loadComponent() {
        loadDouble(element, "minValue", resultComponent::setMin);
        loadDouble(element, "maxValue", resultComponent::setMax);

        loadString(element, "title", resultComponent::setTitle);

        loadString(element, "icon", resultComponent::setIcon);
        loadString(element, "image", resultComponent::setImage);

        componentLoader().loadSizeAttributes(resultComponent, element);
    }
}
