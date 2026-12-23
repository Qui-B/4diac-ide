package org.eclipse.fordiac.ide.efg.graph;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.options.PortAlignment;
import org.eclipse.elk.core.options.PortSide;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.ElkPort;
import org.eclipse.elk.graph.util.ElkGraphUtil;
import org.eclipse.emf.common.util.EList;
import org.eclipse.fordiac.ide.model.libraryElement.BasicFBType;
import org.eclipse.fordiac.ide.model.libraryElement.BlockFBNetworkElement;
import org.eclipse.fordiac.ide.model.libraryElement.CompositeFBType;
import org.eclipse.fordiac.ide.model.libraryElement.ECC;
import org.eclipse.fordiac.ide.model.libraryElement.Event;
import org.eclipse.fordiac.ide.model.libraryElement.EventConnection;
import org.eclipse.fordiac.ide.model.libraryElement.FBNetwork;
import org.eclipse.fordiac.ide.model.libraryElement.IInterfaceElement;
import org.eclipse.fordiac.ide.model.libraryElement.ServiceInterfaceFBType;
import org.eclipse.fordiac.ide.model.libraryElement.SimpleFBType;

public class EFGBuilder {

	public static ElkNode build(FBNetwork rootNetwork) {
		ElkNode rootGraph = ElkGraphUtil.createGraph();
		populateGraph(rootGraph, rootNetwork);
		return rootGraph;
	}

	private static void populateGraph(ElkNode containerNode, FBNetwork fbNetwork) {																				// connections
		Map<BlockFBNetworkElement, ElkNode> nodes = new HashMap<>();

		List<BlockFBNetworkElement> FBelements = fbNetwork.getBlockFBNetworkElements().toList();
		for (BlockFBNetworkElement element : FBelements) {
			ElkNode node = createFBNode(containerNode, element);
			nodes.put(element, node);
		}
		for (EventConnection edge : fbNetwork.getEventConnections()) { //create edges between fbs
			IInterfaceElement src = edge.getSource();
			IInterfaceElement dst = edge.getDestination();
			if (src == null || dst == null) {
				continue;
			}
			ElkNode srcNode = nodes.get(src.getBlockFBNetworkElement());
			ElkNode dstNode = nodes.get(dst.getBlockFBNetworkElement());
			ElkPort srcPort = findPort(srcNode, src.getName());
			ElkPort dstPort = findPort(dstNode, dst.getName());
			if (srcPort != null && dstPort != null) {
				ElkGraphUtil.createSimpleEdge(srcPort, dstPort);
			}
		}
	}

	private static ElkNode createFBNode(ElkNode parentNode, BlockFBNetworkElement fbElement) {
		ElkNode node = ElkGraphUtil.createNode(parentNode); // assign to graph here to ensure inner edges get assigned  correctly
		node.setIdentifier(fbElement.getName());
		ElkGraphUtil.createLabel(fbElement.getName(), node);
		createPorts(node, fbElement);
		if (fbElement.getType() instanceof CompositeFBType cfb) { // create child nodes of compositefbType
			populateGraph(node, cfb.getFBNetwork());
		}
		createInnerEdges(node, fbElement);

		return node;
	}

	private static void createPorts(ElkNode targetNode, BlockFBNetworkElement fbElement) {
		var typeIface = fbElement.getTypeInterface();
		if (typeIface.getEventInputs().isEmpty() || typeIface.getEventOutputs().isEmpty()) {
			return;
		}
		EList<Event> eventInputs = typeIface.getEventInputs();
		EList<Event> eventOutputs = typeIface.getEventOutputs();
		for (final Event event : eventInputs) {
			final ElkPort inputPort = ElkGraphUtil.createPort(targetNode);
			inputPort.setIdentifier(event.getName());
			ElkGraphUtil.createLabel(event.getName(), inputPort);
			//set  port constrains here as it would involve delegating and iterating over the whole fbNetwork in the EFGLayouter
			inputPort.setProperty(CoreOptions.PORT_SIDE, PortSide.WEST);
			inputPort.setProperty(CoreOptions.PORT_ALIGNMENT_WEST, PortAlignment.DISTRIBUTED);
		}
		for (final Event event : eventOutputs) {
			final ElkPort outputPort = ElkGraphUtil.createPort(targetNode);
			outputPort.setIdentifier(event.getName());
			ElkGraphUtil.createLabel(event.getName(), outputPort);
			outputPort.setProperty(CoreOptions.PORT_SIDE, PortSide.EAST);
			outputPort.setProperty(CoreOptions.PORT_ALIGNMENT_EAST, PortAlignment.DISTRIBUTED);
		}
	}

	private static void createInnerEdges(ElkNode node, BlockFBNetworkElement fbElement) { // create internal edges and create inner nodes for cfb											// type
		switch (fbElement.getType()) { // edge creation
		case BasicFBType bfb:
			ECC ecc = bfb.getECC();
			// TODO
			break;
		case SimpleFBType sfb: {
			var typeIface = fbElement.getTypeInterface();
			if (typeIface.getEventInputs().isEmpty() || typeIface.getEventOutputs().isEmpty()) {
				break;
			}
			ElkPort source = findPort(node, typeIface.getEventInputs().get(0).getName());
			ElkPort target = findPort(node, typeIface.getEventOutputs().get(0).getName());
			if (source != null && target != null) {
				ElkGraphUtil.createSimpleEdge(source, target);
			}
			break;
		}
		case CompositeFBType cfb: //edges between inner function blocks get created in populateGraph
			for (EventConnection connection : cfb.getFBNetwork().getEventConnections()) {
				IInterfaceElement src = connection.getSource();
				IInterfaceElement dst = connection.getDestination();
				if (src == null || dst == null) {
					continue;
				}
				BlockFBNetworkElement srcElement = src.getBlockFBNetworkElement();
				BlockFBNetworkElement dstElement = dst.getBlockFBNetworkElement();
				ElkPort srcPort = null;
				ElkPort dstPort = null;
				if(srcElement == null && dstElement != null) { //case: cfb-input -> childFB-input
					srcPort = findPort(node, src.getName());
					ElkNode destinationNode = findChildNode(node, dstElement.getName());
					dstPort = findPort(destinationNode, dst.getName());
				}
				else if(srcElement != null && dstElement == null) { //childFB-output -> cfb-output
					ElkNode srcNode = findChildNode(node, srcElement.getName());
					srcPort = findPort(srcNode, src.getName());
					dstPort = findPort(node, dst.getName());
				}
				if (srcPort == null || dstPort == null) {
					continue;
				}
				ElkGraphUtil.createSimpleEdge(srcPort, dstPort);
			}
			break;
		case ServiceInterfaceFBType sifb:
			// TODO
			break;
		default:
			break;
		}
		;
	}

	private static ElkNode findChildNode(ElkNode parent, String name) {
		return parent.getChildren().stream()
				.filter(child -> child.getLabels().stream()
				.anyMatch(label -> name.equals(label.getText())))
				.findFirst()
				.orElse(null);
	}

	private static ElkPort findPort(ElkNode node, String portName) {
		if (node == null) {
			return null;
		}
		return node.getPorts().stream().filter(port -> portName.equals(port.getIdentifier())).findFirst().orElse(null);
	}

}
