package org.eclipse.fordiac.ide.efg.graph;

import java.util.EnumSet;
import org.eclipse.elk.core.RecursiveGraphLayoutEngine;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.options.EdgeRouting;
import org.eclipse.elk.core.options.HierarchyHandling;
import org.eclipse.elk.core.options.NodeLabelPlacement;
import org.eclipse.elk.core.options.PortConstraints;
import org.eclipse.elk.core.options.SizeConstraint;
import org.eclipse.elk.core.util.BasicProgressMonitor;
import org.eclipse.elk.graph.ElkEdge;
import org.eclipse.elk.graph.ElkLabel;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.ElkPort;

public class EFGLayouter {

	public static void layout(ElkNode graph) {
		graph.setProperty(CoreOptions.ALGORITHM, "org.eclipse.elk.layered");
		graph.setProperty(CoreOptions.EDGE_ROUTING, EdgeRouting.POLYLINE);
		graph.setProperty(CoreOptions.HIERARCHY_HANDLING, HierarchyHandling.INCLUDE_CHILDREN);
		setConstraints(graph);

		RecursiveGraphLayoutEngine layoutEngine = new RecursiveGraphLayoutEngine();
		layoutEngine.layout(graph, new BasicProgressMonitor());
	}

	private static void setConstraints(ElkNode node) {
		if (node.getParent() != null) {
			setnodeConstraints(node);
			for (ElkLabel label : node.getLabels()) {
				setLabelConstraints(label);
			}
			for (ElkPort port : node.getPorts()) {
				setPortConstraints(port);
			}
		}

		for (ElkNode childNode : node.getChildren()) {
			setConstraints(childNode);
		}
		for (ElkEdge edge : node.getContainedEdges()) { //after node creation because parent contains inneredges of their direct children
			setContainedEdgeConstraints(edge);
		}
	}
	
	
	private static void setnodeConstraints(ElkNode node) {
		node.setProperty(
				CoreOptions.NODE_SIZE_CONSTRAINTS,
				EnumSet.of(SizeConstraint.PORTS, SizeConstraint.MINIMUM_SIZE));
		node.setProperty(CoreOptions.NODE_SIZE_MINIMUM, new KVector(120.0, 60.0));
		node.setProperty(CoreOptions.NODE_LABELS_PLACEMENT,NodeLabelPlacement.outsideTopCenter());
		node.setProperty(CoreOptions.PORT_CONSTRAINTS, PortConstraints.FIXED_SIDE);
		node.setProperty(CoreOptions.INSIDE_SELF_LOOPS_ACTIVATE, true);
		
	}
	
	private static void setLabelConstraints(ElkLabel label) {
		final org.eclipse.draw2d.Label measureLabel = new org.eclipse.draw2d.Label(label.getText());
		final org.eclipse.draw2d.geometry.Dimension size = measureLabel.getPreferredSize();
		label.setWidth(size.width);
		label.setHeight(size.height);
	}
	
	public static final int PORT_SIZE = 15; //used by renderer
	private static final double PORT_OFFSET = (double) -PORT_SIZE/2;  //negative: toward center, postive: outwards
	private static void setPortConstraints(ElkPort port) {
		port.setWidth(PORT_SIZE);
		port.setHeight(PORT_SIZE);
		port.setProperty(CoreOptions.PORT_ANCHOR, new KVector(PORT_SIZE / 2.0, PORT_SIZE / 2.0));
		port.setProperty(CoreOptions.PORT_BORDER_OFFSET,  PORT_OFFSET);
		port.setProperty(CoreOptions.NODE_LABELS_PLACEMENT, NodeLabelPlacement.outsideTopRight());
	}
	
	private static void setContainedEdgeConstraints(ElkEdge edge) {
		edge.setProperty(CoreOptions.INSIDE_SELF_LOOPS_YO, true);
	}
	
	
	/*private static double getNodeWidth(ElkNode node) {
		return node.getWidth() + 2 * (PORT_SIZE + PORT_OFFSET);
	}
	
	private static double getNodeHeight(ElkNode node) {
		return node.getHeight() + node.getLabels().getFirst().getHeight();
	}*/

}
