package org.eclipse.fordiac.ide.efg.graph;

import java.util.EnumSet;
import org.eclipse.elk.core.RecursiveGraphLayoutEngine;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.options.NodeLabelPlacement;
import org.eclipse.elk.core.options.PortConstraints;
import org.eclipse.elk.core.options.SizeConstraint;
import org.eclipse.elk.core.util.BasicProgressMonitor;
import org.eclipse.elk.graph.ElkLabel;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.ElkPort;

public class EFGLayouter {

	public static void layout(ElkNode graph) { //currently mutates graph in place maybe change it
		setConstraints(graph);
		graph.setProperty(CoreOptions.ALGORITHM, "org.eclipse.elk.layered");
		RecursiveGraphLayoutEngine layoutEngine = new RecursiveGraphLayoutEngine();
        layoutEngine.layout(graph, new BasicProgressMonitor());
	}
	
	private static void setConstraints(ElkNode node) {
		if(node.getParent() != null) { //skip root for generating constraints
			setnodeConstraints(node);
			for(ElkLabel label : node.getLabels()) {  //set label constraints
				setLabelConstraints(label);
			}
			for(ElkPort port : node.getPorts()) {
				setPortConstraints(port);
			}
		}
		for(ElkNode child : node.getChildren()) {
			setConstraints(child);
		}
	}
	
	
	private static void setnodeConstraints(ElkNode node) {
		node.setProperty(
				CoreOptions.NODE_SIZE_CONSTRAINTS,
				EnumSet.of(SizeConstraint.PORTS, SizeConstraint.MINIMUM_SIZE));
		node.setProperty(CoreOptions.NODE_SIZE_MINIMUM, new KVector(120.0, 60.0));
		node.setProperty(CoreOptions.NODE_LABELS_PLACEMENT,NodeLabelPlacement.insideTopCenter());
		node.setProperty(CoreOptions.PORT_CONSTRAINTS, PortConstraints.FIXED_SIDE);
		
	}
	
	private static void setLabelConstraints(ElkLabel label) {
		final org.eclipse.draw2d.Label measureLabel = new org.eclipse.draw2d.Label(label.getText());
		final org.eclipse.draw2d.geometry.Dimension size = measureLabel.getPreferredSize();
		label.setWidth(size.width);
		label.setHeight(size.height);
	}
	
	private static final int PORT_SIZE = 15;
	private static void setPortConstraints(ElkPort port) {
		port.setWidth(PORT_SIZE);
		port.setHeight(PORT_SIZE);
		port.setProperty(CoreOptions.PORT_BORDER_OFFSET, (double) -PORT_SIZE/2);
	}

}
