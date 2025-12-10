// Expense Tracker App
class ExpenseTracker {
    constructor() {
        this.expenses = [];
        this.totalAmount = 0;
        this.init();
    }

    init() {
        this.loadFromStorage();
        this.setupEventListeners();
        this.updateUI();
    }

    setupEventListeners() {
        // Camera button
        document.getElementById('cameraBtn').addEventListener('click', () => this.openCamera());
        
        // Modal buttons
        document.getElementById('cancelBtn').addEventListener('click', () => this.closeExpenseModal());
        document.getElementById('saveBtn').addEventListener('click', () => this.saveExpense());
        document.getElementById('closeCameraBtn').addEventListener('click', () => this.closeCameraModal());
        document.getElementById('captureBtn').addEventListener('click', () => this.capturePhoto());
        
        // Clear all button
        document.getElementById('clearAllBtn').addEventListener('click', () => this.clearAllExpenses());

        // Enter key on amount input
        document.getElementById('amountInput').addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                this.saveExpense();
            }
        });
    }

    async openCamera() {
        const cameraModal = document.getElementById('cameraModal');
        const cameraStream = document.getElementById('cameraStream');

        try {
            const stream = await navigator.mediaDevices.getUserMedia({ 
                video: { facingMode: 'environment' } 
            });
            cameraStream.srcObject = stream;
            cameraModal.classList.add('active');
        } catch (error) {
            console.error('Error accessing camera:', error);
            alert('Unable to access camera. Please check your permissions or use a different browser.');
        }
    }

    closeCameraModal() {
        const cameraModal = document.getElementById('cameraModal');
        const cameraStream = document.getElementById('cameraStream');
        
        // Stop all video streams
        if (cameraStream.srcObject) {
            cameraStream.srcObject.getTracks().forEach(track => track.stop());
        }
        
        cameraModal.classList.remove('active');
    }

    capturePhoto() {
        const cameraStream = document.getElementById('cameraStream');
        const canvas = document.createElement('canvas');
        const context = canvas.getContext('2d');

        // Set canvas size to match video
        canvas.width = cameraStream.videoWidth;
        canvas.height = cameraStream.videoHeight;

        // Draw the current frame
        context.drawImage(cameraStream, 0, 0);

        // Convert to blob
        canvas.toBlob((blob) => {
            const reader = new FileReader();
            reader.onload = (e) => {
                this.currentImageData = e.target.result;
                this.closeCameraModal();
                this.openExpenseModal();
            };
            reader.readAsDataURL(blob);
        }, 'image/jpeg', 0.9);
    }

    openExpenseModal() {
        const modal = document.getElementById('expenseModal');
        const previewImage = document.getElementById('previewImage');
        
        previewImage.src = this.currentImageData;
        modal.classList.add('active');
        
        // Focus on amount input
        setTimeout(() => {
            document.getElementById('amountInput').focus();
        }, 100);
    }

    closeExpenseModal() {
        const modal = document.getElementById('expenseModal');
        modal.classList.remove('active');
        
        // Clear form
        document.getElementById('amountInput').value = '';
        document.getElementById('descriptionInput').value = '';
    }

    saveExpense() {
        const amount = parseFloat(document.getElementById('amountInput').value);
        const description = document.getElementById('descriptionInput').value || 'No description';

        if (!amount || amount <= 0) {
            alert('Please enter a valid amount');
            return;
        }

        const expense = {
            id: Date.now(),
            amount: amount,
            description: description,
            timestamp: new Date().toISOString(),
            imageData: this.currentImageData
        };

        this.expenses.push(expense);
        this.totalAmount += amount;
        this.saveToStorage();
        this.updateUI();
        this.closeExpenseModal();
    }

    deleteExpense(id) {
        const expense = this.expenses.find(e => e.id === id);
        if (!expense) return;

        if (confirm('Are you sure you want to delete this expense?')) {
            this.totalAmount -= expense.amount;
            this.expenses = this.expenses.filter(e => e.id !== id);
            this.saveToStorage();
            this.updateUI();
        }
    }

    clearAllExpenses() {
        if (this.expenses.length === 0) return;

        if (confirm('Are you sure you want to delete all expenses? This cannot be undone.')) {
            this.expenses = [];
            this.totalAmount = 0;
            this.saveToStorage();
            this.updateUI();
        }
    }

    updateUI() {
        // Update total amount
        document.getElementById('totalAmount').textContent = 
            `£${this.totalAmount.toFixed(2)}`;

        // Update expenses list
        const expensesList = document.getElementById('expensesList');
        const clearAllBtn = document.getElementById('clearAllBtn');

        if (this.expenses.length === 0) {
            expensesList.innerHTML = `
                <div class="empty-state">
                    <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                        <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
                        <circle cx="8.5" cy="8.5" r="1.5"></circle>
                        <polyline points="21 15 16 10 5 21"></polyline>
                    </svg>
                    <p>No receipts yet</p>
                    <p class="empty-subtitle">Take a photo to get started</p>
                </div>
            `;
            clearAllBtn.style.display = 'none';
        } else {
            clearAllBtn.style.display = 'block';
            expensesList.innerHTML = this.expenses
                .sort((a, b) => b.timestamp.localeCompare(a.timestamp))
                .map(expense => this.createExpenseCard(expense))
                .join('');

            // Add delete event listeners
            this.expenses.forEach(expense => {
                const deleteBtn = document.querySelector(`[data-delete-id="${expense.id}"]`);
                if (deleteBtn) {
                    deleteBtn.addEventListener('click', () => this.deleteExpense(expense.id));
                }
            });
        }
    }

    createExpenseCard(expense) {
        const date = new Date(expense.timestamp);
        const formattedDate = date.toLocaleDateString('en-GB', {
            day: 'numeric',
            month: 'short',
            year: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });

        return `
            <div class="expense-card">
                <img src="${expense.imageData}" alt="Receipt" class="expense-image">
                <div class="expense-details">
                    <div class="expense-amount">£${expense.amount.toFixed(2)}</div>
                    <div class="expense-description">${expense.description}</div>
                    <div class="expense-timestamp">${formattedDate}</div>
                    <div class="expense-actions">
                        <button class="btn btn-danger btn-small" data-delete-id="${expense.id}">
                            Delete
                        </button>
                    </div>
                </div>
            </div>
        `;
    }

    saveToStorage() {
        try {
            localStorage.setItem('expenses', JSON.stringify(this.expenses));
            localStorage.setItem('totalAmount', this.totalAmount.toString());
        } catch (error) {
            console.error('Error saving to storage:', error);
            alert('Unable to save data. Storage might be full.');
        }
    }

    loadFromStorage() {
        try {
            const savedExpenses = localStorage.getItem('expenses');
            const savedTotal = localStorage.getItem('totalAmount');

            if (savedExpenses) {
                this.expenses = JSON.parse(savedExpenses);
            }

            if (savedTotal) {
                this.totalAmount = parseFloat(savedTotal);
            }
        } catch (error) {
            console.error('Error loading from storage:', error);
        }
    }
}

// Initialize the app when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    new ExpenseTracker();
});
