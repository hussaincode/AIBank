export const SERVICES = [
  { key: 'accounts', name: 'Accounts', basePath: '/accounts', listField: 'userId', fields: ['userId', 'type', 'status', 'balance'] },
  { key: 'ledger', name: 'Ledger', basePath: '/ledger', listField: 'accountId', fields: ['accountId', 'amount', 'direction', 'type', 'referenceId'] },
  { key: 'payments', name: 'Payments', basePath: '/payments', listField: 'fromAccountId', fields: ['fromAccountId', 'toAccountId', 'amount'] },
  { key: 'kyc', name: 'KYC', basePath: '/kyc', listField: 'userId', fields: ['userId', 'status', 'documentType', 'documentId'] },
  { key: 'loans', name: 'Loans', basePath: '/loans', listField: 'userId', fields: ['userId', 'principal', 'rate', 'termMonths', 'status'] },
  { key: 'cards', name: 'Cards', basePath: '/cards', listField: 'userId', fields: ['userId', 'cardNumberMasked', 'type', 'status'] },
  { key: 'limits', name: 'Limits', basePath: '/limits', listField: 'accountId', fields: ['accountId', 'dailyLimit', 'monthlyLimit', 'currency'] },
  { key: 'audit', name: 'Audit', basePath: '/audit', listField: 'actorId', fields: ['actorId', 'action', 'resourceType', 'resourceId'] },
  { key: 'reports', name: 'Reports', basePath: '/reports', listField: 'userId', fields: ['userId', 'type', 'status'] },
  { key: 'fraud', name: 'Fraud', basePath: '/fraud', listField: 'transactionId', fields: ['transactionId', 'status', 'score'] }
]
