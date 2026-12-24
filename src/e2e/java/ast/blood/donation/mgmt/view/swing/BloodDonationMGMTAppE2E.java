package ast.blood.donation.mgmt.view.swing;

import org.junit.ClassRule;
import org.junit.runner.RunWith;

import org.testcontainers.containers.MongoDBContainer;

import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;

@RunWith(GUITestRunner.class)
public class BloodDonationMGMTAppE2E extends AssertJSwingJUnitTestCase {

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:4.4.18");

	@Override
	protected void onSetUp() throws Exception {
		// TODO Auto-generated method stub

	}

}