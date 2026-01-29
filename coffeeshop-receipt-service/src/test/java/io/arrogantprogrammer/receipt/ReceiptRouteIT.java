package io.arrogantprogrammer.receipt;

import io.quarkus.test.junit.QuarkusIntegrationTest;

/**
 * Native integration test for the receipt service.
 * Re-runs all ReceiptRouteTest cases against the native executable.
 */
@QuarkusIntegrationTest
class ReceiptRouteIT extends ReceiptRouteTest {
}
