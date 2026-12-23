package org.eclipse.fordiac.ide.efg.view;

import org.eclipse.draw2d.FigureCanvas;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.ui.part.ViewPart;

public class EFGView extends ViewPart {
	public static final String ID = "org.eclipse.fordiac.ide.efg.view.EFGView";
	
	private FigureCanvas canvas;
	
	@Override
	public void createPartControl(final Composite parent) {
		canvas = new FigureCanvas(parent, SWT.H_SCROLL | SWT.V_SCROLL | SWT.DOUBLE_BUFFERED);
	}

	@Override
	public void setFocus() {
		if (canvas != null && !canvas.isDisposed()) {
			canvas.setFocus();
		}
	}

	public void displayGraph(ElkNode graph) {
		canvas.setContents(EFGRenderer.buildNodeFig(graph));
	}
}
