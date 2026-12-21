package ast.blood.donation.mgmt.view.swing;

import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.runner.RunWith;

@RunWith(GUITestRunner.class)
public class BloodMGMTSwingViewTest extends AssertJSwingJUnitTestCase {

	private FrameFixture window;
	private BloodMGMTSwingView bloodMGMTSwingView;

	@Override
	protected void onSetUp() {
		GuiActionRunner.execute(() -> {
			bloodMGMTSwingView = new BloodMGMTSwingView();
			return bloodMGMTSwingView;
		});

		window = new FrameFixture(robot(), bloodMGMTSwingView);
		window.show();
	}

}
