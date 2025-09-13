package de.bytestore.system.components;

import io.jmix.flowui.kit.meta.StudioComponent;
import io.jmix.flowui.kit.meta.StudioProperty;
import io.jmix.flowui.kit.meta.StudioPropertyType;
import io.jmix.flowui.kit.meta.StudioUiKit;

/**
 * The StudioComponents interface is an annotated Jmix Studio UI Kit extension that integrates custom components into the Jmix framework.
 * This interface is used to define and describe the custom component "Statistics Card," enabling its use in Jmix UI XML descriptors.
 *
 * The "Statistics Card" component is a flexible UI element intended for displaying statistical data with configurable properties such as alignment, dimensions, visibility, and more
 * .
 *
 * Annotations:
 * - {@code @StudioUiKit}: Marks this interface as a Jmix UI Kit module, allowing integration of custom components.
 * - {@code @StudioComponent}: Declares the metadata and configuration of the "Statistics Card" component to be integrated into the Jmix UI system.
 *
 * Component properties include:
 * - General Attributes: Component ID, alignment, CSS style, column span, and visibility.
 * - Size Attributes: Dimensions such as height, width, max and min height/width.
 * - Card Specific Attributes: Range values, icon configuration, and additional customization options.
 *
 * Refer to the official documentation for more details on extending Jmix UI or using the provided custom statistics card component.
 *
 * Documentation URL: https://docs.jmix.io/jmix/flow-ui/vc/creating-components/integrating-into-jmix-ui.html
 */
@StudioUiKit
public interface StudioComponents {
    /**
     * The statisticscard method defines a custom UI component, Statistics Card,
     * which can be used within the JMix framework to display statistical data in
     * a stylized card format. This method utilizes the @StudioComponent annotation
     * to provide metadata that enables the integration of the component into
     * JMix Studio Designer.
     *
     * The component supports various configurable properties, such as:
     *
     * 1. Common attributes:
     * - `id`: Unique identifier for the component.
     * - `alignSelf`: Alignment option within the layout, with choices like START,
     *   END, CENTER, etc., and default value AUTO.
     * - `css`: Custom CSS class to style the component.
     * - `colspan`: Number of grid columns the component spans.
     * - `visible`: Visibility control of the component, defaults to true.
     *
     * 2. Size attributes:
     * - `height`: Sets the height of the component.
     * - `width`: Sets the width of the component.
     * - `maxHeight`: Sets the maximum height of the component.
     * - `maxWidth`: Sets the maximum width of the component.
     * - `minHeight`: Sets the minimum height of the component.
     * - `minWidth`: Sets the minimum width of the component.
     *
     * 3. Card-specific attributes:
     * - `min`: Minimum value for the statistics card, defaults to 0.
     * - `max`: Maximum value for the statistics card, defaults to 100.
     * - `icon`: Icon to display on the statistics card, which utilizes the
     *   com.vaadin.flow.component.icon.Icon parameter.
     *
     * This component is categorized as "Components" within JMix Studio, and it
     * is identified by the XML element "statisticscard". The namespace and
     * alias used are "http://byte-store.de/schema/system-components" and "system",
     * respectively.
     */
    // https://docs.jmix.io/jmix/flow-ui/vc/creating-components/integrating-into-jmix-ui.html
    @StudioComponent(
            name = "Statistics Card",
            classFqn = "de.bytestore.system.components.system.StatisticsCard",
            category = "Components",
            xmlElement = "statisticscard",
            xmlns = "http://byte-store.de/schema/system-components",
            xmlnsAlias = "system",
            properties = {
                    /* Common attributes */
                    @StudioProperty(xmlAttribute = "id", type = StudioPropertyType.COMPONENT_ID),
                    @StudioProperty(xmlAttribute = "alignSelf", type = StudioPropertyType.ENUMERATION,
                            classFqn = "com.vaadin.flow.component.orderedlayout.FlexComponent$Alignment",
                            defaultValue = "AUTO",
                            options = {"START", "END", "CENTER", "STRETCH", "BASELINE", "AUTO"}),
                    @StudioProperty(xmlAttribute = "css", type = StudioPropertyType.STRING),
                    @StudioProperty(xmlAttribute = "colspan", type = StudioPropertyType.INTEGER),
                    @StudioProperty(xmlAttribute = "visible", type = StudioPropertyType.BOOLEAN,
                            defaultValue = "true"),
                    /* Size attributes */
                    @StudioProperty(xmlAttribute = "height", type = StudioPropertyType.SIZE),
                    @StudioProperty(xmlAttribute = "width", type = StudioPropertyType.SIZE),
                    @StudioProperty(xmlAttribute = "maxHeight", type = StudioPropertyType.SIZE),
                    @StudioProperty(xmlAttribute = "maxWidth", type = StudioPropertyType.SIZE),
                    @StudioProperty(xmlAttribute = "minHeight", type = StudioPropertyType.SIZE),
                    @StudioProperty(xmlAttribute = "minWidth", type = StudioPropertyType.SIZE),
                    /* Card attributes */
                    @StudioProperty(xmlAttribute = "min", type = StudioPropertyType.DOUBLE,
                            defaultValue = "0"),
                    @StudioProperty(xmlAttribute = "max", type = StudioPropertyType.DOUBLE,
                            defaultValue = "100"),
                    @StudioProperty(xmlAttribute = "icon", type = StudioPropertyType.ICON, setParameterFqn = "com.vaadin.flow.component.icon.Icon")
            }
    )
    void statisticscard();
}
