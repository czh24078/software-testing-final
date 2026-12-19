/* =====================================================================
   云海银行 · 前端交互脚本（原生 JS，无第三方依赖）
   ===================================================================== */
(function () {
    'use strict';

    var ctx = window.APP_CTX || '';

    /**
     * 统一 POST 请求（表单编码 + Ajax 标识）
     */
    function post(url, data) {
        var params = new URLSearchParams();
        Object.keys(data || {}).forEach(function (key) {
            params.append(key, data[key] === undefined || data[key] === null ? '' : data[key]);
        });
        return fetch(ctx + url, {
            method: 'POST',
            headers: {
                'X-Requested-With': 'XMLHttpRequest',
                'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'
            },
            body: params.toString()
        }).then(function (response) {
            return response.json();
        });
    }

    /**
     * 统一 GET 请求
     */
    function get(url) {
        return fetch(ctx + url, {
            headers: {'X-Requested-With': 'XMLHttpRequest'}
        }).then(function (response) {
            return response.json();
        });
    }

    /**
     * 轻提示
     */
    function toast(message) {
        var el = document.getElementById('globalToast');
        if (!el) {
            el = document.createElement('div');
            el.id = 'globalToast';
            el.className = 'toast';
            document.body.appendChild(el);
        }
        el.textContent = message;
        el.classList.add('show');
        clearTimeout(el._timer);
        el._timer = setTimeout(function () {
            el.classList.remove('show');
        }, 2400);
    }

    /**
     * 处理统一响应：成功回调 / 未登录跳转 / 失败提示
     */
    function handle(res, onSuccess) {
        if (res.code === 200) {
            toast(res.message || '操作成功');
            if (onSuccess) {
                onSuccess(res);
            }
        } else if (res.code === 401) {
            location.href = ctx + '/login';
        } else {
            toast(res.message || '操作失败');
        }
    }

    /**
     * 读取输入框金额，未填写时提示
     */
    function readAmount(id, tip) {
        var input = document.getElementById(id);
        var value = input ? input.value.trim() : '';
        if (!value) {
            toast(tip || '请输入金额');
            return null;
        }
        return value;
    }

    /**
     * 账户列表页：行内存款
     */
    function deposit(accountId) {
        var amount = readAmount('amt-' + accountId, '请输入存款金额');
        if (!amount) {
            return;
        }
        post('/account/deposit', {accountId: accountId1, amount: amount}).then(function (res) {
            handle(res, function () {
                setTimeout(function () {
                    location.reload();
                }, 600);
            });
        }).catch(function () {
            toast('网络异常，请稍后重试');
        });
    }

    /**
     * 账户列表页：行内取款
     */
    function withdraw(accountId) {
        var amount = readAmount('amt-' + accountId, '请输入取款金额');
        if (!amount) {
            return;
        }
        post('/account/withdraw', {accountId: accountId, amount: amount}).then(function (res) {
            handle(res, function () {
                setTimeout(function () {
                    location.reload();
                }, 600);
            });
        }).catch(function () {
            toast('网络异常，请稍后重试');
        });
    }

    /**
     * 账户明细页：快捷存取款
     */
    function quickDeposit(accountId) {
        var amount = readAmount('quickAmount', '请输入存款金额');
        if (!amount) {
            return;
        }
        post('/account/deposit', {accountId: accountId, amount: amount}).then(function (res) {
            handle(res, function () {
                setTimeout(function () {
                    location.reload();
                }, 600);
            });
        });
    }

    function quickWithdraw(accountId) {
        var amount = readAmount('quickAmount', '请输入取款金额');
        if (!amount) {
            return;
        }
        post('/account/withdraw', {accountId: accountId, amount: amount}).then(function (res) {
            handle(res, function () {
                setTimeout(function () {
                    location.reload();
                }, 600);
            });
        });
    }

    /**
     * 转账表单提交
     */
    function submitTransfer(event) {
        if (event) {
            event.preventDefault();
        }
        var form = document.getElementById('transferForm1');
        if (!form) {
            return false;
        }
        var data = {
            fromAccountId: form.fromAccountId.value,
            toAccountNo: form.toAccountNo.value.trim(),
            amount: form.amount.value.trim(),
            remark: form.remark.value.trim()
        };
        if (!data.toAccountNo) {
            toast('请输入转入账号');
            return false;
        }
        if (!data.amount) {
            toast('请输入转账金额');
            return false;
        }
        if (!confirm('确认转账 ' + data.amount + ' 元至 ' + data.toAccountNo + ' ？')) {
            return false;
        }
        var btn = document.getElementById('transferBtn');
        if (btn) {
            btn.disabled = true;
        }
        post('/transfer/submit', data).then(function (res) {
            if (res.code === 200) {
                toast('转账成功，正在跳转…');
                setTimeout(function () {
                    location.href = ctx + '/account/detail?id=' + data.fromAccountId;
                }, 800);
            } else {
                if (btn) {
                    btn.disabled = false;
                }
                handle(res);
            }
        }).catch(function () {
            if (btn) {
                btn.disabled = false;
            }
            toast('网络异常，请稍后重试');
        });
        return false;
    }

    /**
     * 贷款还款
     */
    function repay(loanId) {
        var amount = readAmount('repay-' + loanId, '请输入还款金额');
        if (!amount) {
            return;
        }
        if (!confirm('确认从还款账户扣款 ' + amount + ' 元？')) {
            return;
        }
        post('/loan/repay', {loanId: loanId, amount: amount}).then(function (res) {
            handle(res, function () {
                setTimeout(function () {
                    location.reload();
                }, 700);
            });
        });
    }

    /**
     * 修改登录密码
     */
    function changePassword(event) {
        if (event) {
            event.preventDefault();
        }
        var form = document.getElementById('pwdForm');
        if (!form) {
            return false;
        }
        var data = {
            oldPassword: form.oldPassword.value,
            newPassword: form.newPassword.value,
            confirmPassword: form.confirmPassword.value
        };
        if (!data.oldPassword || !data.newPassword) {
            toast('请填写完整的密码信息');
            return false;
        }
        if (data.newPassword !== data.confirmPassword) {
            toast('两次输入的新密码不一致');
            return false;
        }
        post('/customer/password', data).then(function (res) {
            if (res.code === 200) {
                toast('密码修改成功，请重新登录');
                setTimeout(function () {
                    location.href = ctx + '/logout';
                }, 900);
            } else {
                handle(res);
            }
        });
        return false;
    }

    /* ==================== 后台管理 ==================== */

    function accountStatus(id, status) {
        post('/admin/account/status', {id: id, status: status}).then(function (res) {
            handle(res, function () {
                setTimeout(function () {
                    location.reload();
                }, 500);
            });
        });
    }

    function customerStatus(id, status) {
        post('/admin/customer/status', {id: id, status: status}).then(function (res) {
            handle(res, function () {
                setTimeout(function () {
                    location.reload();
                }, 500);
            });
        });
    }

    function counterOp(url, accountInputId, amountInputId, tip) {
        var noInput = document.getElementById(accountInputId);
        var amtInput = document.getElementById(amountInputId);
        var accountNo = noInput ? noInput.value.trim() : '';
        var amount = amtInput ? amtInput.value.trim() : '';
        if (!accountNo) {
            toast('请输入账号');
            return;
        }
        if (!amount) {
            toast(tip || '请输入金额');
            return;
        }
        post(url, {accountNo: accountNo, amount: amount}).then(function (res) {
            if (res.code === 200) {
                toast(res.message + '，当前余额 ' + res.data + ' 元');
                if (amtInput) {
                    amtInput.value = '';
                }
            } else {
                handle(res);
            }
        });
    }

    function counterDeposit() {
        counterOp('/admin/account/deposit', 'counterAccountNo', 'counterAmount', '请输入存款金额');
    }

    function counterWithdraw() {
        counterOp('/admin/account/withdraw', 'counterAccountNo', 'counterAmount', '请输入取款金额');
    }

    function loanApprove(id) {
        var remark = window.prompt('请输入审批意见（可留空）', '资质良好，审批通过');
        if (remark === null) {
            return;
        }
        post('/admin/loan/approve', {id: id, remark: remark}).then(function (res) {
            handle(res, function () {
                setTimeout(function () {
                    location.reload();
                }, 600);
            });
        });
    }

    function loanReject(id) {
        var remark = window.prompt('请输入拒绝原因', '综合评估未通过');
        if (remark === null) {
            return;
        }
        post('/admin/loan/reject', {id: id, remark: remark}).then(function (res) {
            handle(res, function () {
                setTimeout(function () {
                    location.reload();
                }, 600);
            });
        });
    }

    window.Bank = {
        post: post,
        get: get,
        toast: toast,
        deposit: deposit,
        withdraw: withdraw,
        quickDeposit: quickDeposit,
        quickWithdraw: quickWithdraw,
        submitTransfer: submitTransfer,
        repay: repay,
        changePassword: changePassword,
        accountStatus: accountStatus,
        customerStatus: customerStatus,
        counterDeposit: counterDeposit,
        counterWithdraw: counterWithdraw,
        loanApprove: loanApprove,
        loanReject: loanReject
    };
})();
