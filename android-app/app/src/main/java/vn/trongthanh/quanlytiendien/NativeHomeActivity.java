package vn.trongthanh.quanlytiendien;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NativeHomeActivity extends Activity {
    private MobileApiClient apiClient;
    private ExecutorService networkExecutor;
    private CustomerSession customerSession;
    private boolean returningFromPortal;

    private LinearLayout loginPanel;
    private LinearLayout dashboardPanel;
    private LinearLayout invoiceSearch;
    private LinearLayout invoiceResult;
    private EditText customerCodeInput;
    private EditText passwordInput;
    private EditText invoiceMonthInput;
    private EditText invoiceYearInput;
    private ProgressBar progressBar;
    private TextView loginStatus;
    private TextView accountWelcome;
    private TextView accountDetails;
    private TextView invoiceStatus;
    private TextView invoicePeriod;
    private TextView invoiceReadings;
    private TextView invoiceAmount;
    private TextView invoicePaymentStatus;
    private Button loginButton;
    private Button invoiceButton;
    private Button logoutButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_native_home);

        apiClient = new MobileApiClient(MainActivity.getWebsiteUrl());
        networkExecutor = Executors.newSingleThreadExecutor();
        bindViews();
        setDefaultInvoicePeriod();
        bindActions();
        restoreSession();
    }

    private void bindViews() {
        loginPanel = findViewById(R.id.nativeLoginPanel);
        dashboardPanel = findViewById(R.id.nativeDashboardPanel);
        invoiceSearch = findViewById(R.id.nativeInvoiceSearch);
        invoiceResult = findViewById(R.id.nativeInvoiceResult);
        customerCodeInput = findViewById(R.id.nativeCustomerCode);
        passwordInput = findViewById(R.id.nativePassword);
        invoiceMonthInput = findViewById(R.id.nativeInvoiceMonth);
        invoiceYearInput = findViewById(R.id.nativeInvoiceYear);
        progressBar = findViewById(R.id.nativeProgress);
        loginStatus = findViewById(R.id.nativeLoginStatus);
        accountWelcome = findViewById(R.id.nativeWelcome);
        accountDetails = findViewById(R.id.nativeAccountDetails);
        invoiceStatus = findViewById(R.id.nativeInvoiceStatus);
        invoicePeriod = findViewById(R.id.nativeInvoicePeriod);
        invoiceReadings = findViewById(R.id.nativeInvoiceReadings);
        invoiceAmount = findViewById(R.id.nativeInvoiceAmount);
        invoicePaymentStatus = findViewById(R.id.nativeInvoicePaymentStatus);
        loginButton = findViewById(R.id.nativeLoginButton);
        invoiceButton = findViewById(R.id.nativeInvoiceButton);
        logoutButton = findViewById(R.id.nativeLogoutButton);
    }

    private void setDefaultInvoicePeriod() {
        Calendar calendar = Calendar.getInstance();
        invoiceMonthInput.setText(String.valueOf(calendar.get(Calendar.MONTH) + 1));
        invoiceYearInput.setText(String.valueOf(calendar.get(Calendar.YEAR)));
    }

    private void bindActions() {
        loginButton.setOnClickListener(view -> login());
        invoiceButton.setOnClickListener(view -> loadInvoice());
        logoutButton.setOnClickListener(view -> logout());
        findViewById(R.id.nativeWebLoginButton).setOnClickListener(view -> openWebsite(null));
        findViewById(R.id.nativeOpenPortalButton).setOnClickListener(view ->
                openWebsite(customerSession.isAdmin() ? "admin" : "customer"));
    }

    private void restoreSession() {
        setBusy(true);
        loginStatus.setText("Đang kiểm tra phiên đăng nhập...");
        networkExecutor.execute(() -> {
            try {
                CustomerSession restoredSession = apiClient.getCurrentSession();
                postToUi(() -> showDashboard(restoredSession));
            } catch (IOException exception) {
                postToUi(() -> {
                    showLogin();
                    if (exception instanceof MobileApiClient.ApiException
                            && ((MobileApiClient.ApiException) exception).isUnauthorized()) {
                        loginStatus.setText("");
                    } else {
                        showLoginMessage(
                                "Không thể khôi phục phiên: " + exception.getMessage(),
                                true);
                    }
                });
            } finally {
                postToUi(() -> setBusy(false));
            }
        });
    }

    private void login() {
        String customerCode = customerCodeInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        if (customerCode.isEmpty() || password.isEmpty()) {
            showLoginMessage("Vui lòng nhập mã khách hàng và mật khẩu.", true);
            return;
        }

        setBusy(true);
        showLoginMessage("Đang xác thực tài khoản...", false);
        networkExecutor.execute(() -> {
            try {
                CustomerSession result = apiClient.login(customerCode, password);
                postToUi(() -> {
                    passwordInput.setText("");
                    showDashboard(result);
                });
            } catch (IOException exception) {
                postToUi(() -> showLoginMessage(exception.getMessage(), true));
            } finally {
                postToUi(() -> setBusy(false));
            }
        });
    }

    private void loadInvoice() {
        final InvoicePeriod period;
        try {
            int month = Integer.parseInt(invoiceMonthInput.getText().toString().trim());
            int year = Integer.parseInt(invoiceYearInput.getText().toString().trim());
            period = InvoicePeriod.of(month, year);
        } catch (NumberFormatException exception) {
            showInvoiceMessage("Hãy nhập tháng và năm hợp lệ.", true);
            return;
        } catch (IllegalArgumentException exception) {
            showInvoiceMessage("Tháng phải từ 1 đến 12 và năm từ 2000 đến 2100.", true);
            return;
        }

        invoiceButton.setEnabled(false);
        showInvoiceMessage("Đang tải thông tin hóa đơn...", false);
        networkExecutor.execute(() -> {
            try {
                InvoiceSummary invoice = apiClient.getInvoice(period);
                postToUi(() -> displayInvoice(invoice));
            } catch (IOException exception) {
                postToUi(() -> {
                    invoiceResult.setVisibility(View.GONE);
                    showInvoiceMessage(exception.getMessage(), true);
                });
            } finally {
                postToUi(() -> invoiceButton.setEnabled(true));
            }
        });
    }

    private void displayInvoice(InvoiceSummary invoice) {
        invoicePeriod.setText("Hóa đơn kỳ " + invoice.getPeriod());
        invoiceReadings.setText(
                "Chỉ số cũ: " + invoice.getOldReading()
                        + " kWh  ·  Chỉ số mới: " + invoice.getNewReading()
                        + " kWh\nĐiện năng tiêu thụ: " + invoice.getConsumption() + " kWh");
        NumberFormat currency = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
        invoiceAmount.setText(currency.format(invoice.getTotal()) + " đ");
        boolean paid = "dathanhtoan".equalsIgnoreCase(invoice.getStatus());
        invoicePaymentStatus.setText(paid ? "Trạng thái: Đã thanh toán" : "Trạng thái: Chưa thanh toán");
        invoicePaymentStatus.setTextColor(getColor(paid ? R.color.native_success : R.color.native_muted));
        invoiceResult.setVisibility(View.VISIBLE);
        showInvoiceMessage("", false);
    }

    private void showDashboard(CustomerSession session) {
        customerSession = session;
        loginPanel.setVisibility(View.GONE);
        dashboardPanel.setVisibility(View.VISIBLE);
        invoiceSearch.setVisibility(session.isAdmin() ? View.GONE : View.VISIBLE);
        accountWelcome.setText("Xin chào, " + session.getFullName());
        String role = session.isAdmin() ? "Quản trị viên" : "Khách hàng";
        accountDetails.setText(role + "  ·  " + session.getCustomerCode());
        invoiceResult.setVisibility(View.GONE);
    }

    private void showLogin() {
        customerSession = null;
        dashboardPanel.setVisibility(View.GONE);
        loginPanel.setVisibility(View.VISIBLE);
    }

    private void showLoginMessage(String text, boolean error) {
        loginStatus.setText(text == null ? "Không thể đăng nhập." : text);
        loginStatus.setTextColor(getColor(error ? R.color.native_error : R.color.native_muted));
    }

    private void showInvoiceMessage(String text, boolean error) {
        invoiceStatus.setText(text);
        invoiceStatus.setTextColor(getColor(error ? R.color.native_error : R.color.native_muted));
    }

    private void setBusy(boolean busy) {
        progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
        loginButton.setEnabled(!busy);
        logoutButton.setEnabled(!busy);
    }

    private void logout() {
        setBusy(true);
        networkExecutor.execute(() -> {
            IOException failure = null;
            try {
                apiClient.logout();
            } catch (IOException exception) {
                failure = exception;
            }

            IOException logoutFailure = failure;
            postToUi(() -> {
                showLogin();
                passwordInput.setText("");
                customerCodeInput.requestFocus();
                showLoginMessage(
                        logoutFailure == null ? "Đã đăng xuất." : "Đã xóa phiên trên thiết bị; máy chủ chưa xác nhận đăng xuất.",
                        logoutFailure != null);
                setBusy(false);
            });
        });
    }

    private void openWebsite(String destination) {
        Intent intent = new Intent(this, MainActivity.class);
        if (destination != null) {
            intent.putExtra(MainActivity.EXTRA_DESTINATION, destination);
        }
        startActivity(intent);
        returningFromPortal = destination != null;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!returningFromPortal || customerSession == null || networkExecutor == null || networkExecutor.isShutdown()) {
            return;
        }

        returningFromPortal = false;
        networkExecutor.execute(() -> {
            try {
                CustomerSession currentSession = apiClient.getCurrentSession();
                postToUi(() -> showDashboard(currentSession));
            } catch (IOException exception) {
                postToUi(() -> {
                    showLogin();
                    showLoginMessage(
                            "Phiên đăng nhập không còn hợp lệ: " + exception.getMessage(),
                            true);
                });
            }
        });
    }

    private void postToUi(Runnable action) {
        runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                action.run();
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (networkExecutor != null) {
            networkExecutor.shutdownNow();
        }
        super.onDestroy();
    }
}
