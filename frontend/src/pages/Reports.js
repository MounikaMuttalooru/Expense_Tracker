import React, { useState, useEffect } from 'react';
import { expenseAPI, categoryAPI } from '../services/api';
import { FiDownload, FiBarChart2, FiPieChart, FiTrendingUp, FiCalendar, FiDollarSign } from 'react-icons/fi';
import toast from 'react-hot-toast';
import LoadingSpinner from '../components/LoadingSpinner';

const Reports = () => {
  const [expenses, setExpenses] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedPeriod, setSelectedPeriod] = useState('month');
  const [selectedYear, setSelectedYear] = useState(new Date().getFullYear());
  const [selectedMonth, setSelectedMonth] = useState(new Date().getMonth() + 1);

  useEffect(() => {
    loadData();
  }, [selectedPeriod, selectedYear, selectedMonth]);

  const loadData = async () => {
    try {
      setLoading(true);
      const [expensesRes, categoriesRes] = await Promise.all([
        expenseAPI.getAll(),
        categoryAPI.getAll()
      ]);
      setExpenses(expensesRes.data);
      setCategories(categoriesRes.data);
    } catch (error) {
      toast.error('Failed to load data');
    } finally {
      setLoading(false);
    }
  };

  const getFilteredExpenses = () => {
    const now = new Date();
    let startDate, endDate;

    if (selectedPeriod === 'month') {
      startDate = new Date(selectedYear, selectedMonth - 1, 1);
      endDate = new Date(selectedYear, selectedMonth, 0);
    } else if (selectedPeriod === 'year') {
      startDate = new Date(selectedYear, 0, 1);
      endDate = new Date(selectedYear, 11, 31);
    } else {
      // All time
      startDate = new Date(0);
      endDate = now;
    }

    return expenses.filter(expense => {
      const expenseDate = new Date(expense.date);
      return expenseDate >= startDate && expenseDate <= endDate;
    });
  };

  const getCategoryStats = () => {
    const filteredExpenses = getFilteredExpenses();
    const stats = {};

    filteredExpenses.forEach(expense => {
      const category = categories.find(c => c.id === expense.categoryId);
      const categoryName = category?.name || 'Unknown';
      
      if (!stats[categoryName]) {
        stats[categoryName] = {
          amount: 0,
          count: 0,
          color: category?.color || '#6B7280'
        };
      }
      
      stats[categoryName].amount += parseFloat(expense.amount);
      stats[categoryName].count += 1;
    });

    return Object.entries(stats).map(([name, data]) => ({
      name,
      amount: data.amount,
      count: data.count,
      color: data.color,
      percentage: (data.amount / getTotalAmount()) * 100
    })).sort((a, b) => b.amount - a.amount);
  };

  const getTotalAmount = () => {
    return getFilteredExpenses().reduce((sum, expense) => sum + parseFloat(expense.amount), 0);
  };

  const getAverageAmount = () => {
    const filteredExpenses = getFilteredExpenses();
    return filteredExpenses.length > 0 ? getTotalAmount() / filteredExpenses.length : 0;
  };

  const getMonthlyTrend = () => {
    const months = [];
    const amounts = [];
    
    for (let i = 0; i < 12; i++) {
      const month = new Date(selectedYear, i, 1);
      const monthExpenses = expenses.filter(expense => {
        const expenseDate = new Date(expense.date);
        return expenseDate.getFullYear() === selectedYear && expenseDate.getMonth() === i;
      });
      
      const monthTotal = monthExpenses.reduce((sum, expense) => sum + parseFloat(expense.amount), 0);
      
      months.push(month.toLocaleDateString('en-US', { month: 'short' }));
      amounts.push(monthTotal);
    }
    
    return { months, amounts };
  };

  const exportToCSV = () => {
    const filteredExpenses = getFilteredExpenses();
    const headers = ['Date', 'Description', 'Category', 'Amount', 'Notes'];
    const csvContent = [
      headers.join(','),
      ...filteredExpenses.map(expense => {
        const category = categories.find(c => c.id === expense.categoryId);
        return [
          new Date(expense.date).toLocaleDateString(),
          `"${expense.description}"`,
          category?.name || 'Unknown',
          expense.amount,
          `"${expense.notes || ''}"`
        ].join(',');
      })
    ].join('\n');

    const blob = new Blob([csvContent], { type: 'text/csv' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `expenses-${selectedPeriod}-${selectedYear}.csv`;
    a.click();
    window.URL.revokeObjectURL(url);
    toast.success('CSV exported successfully');
  };

  if (loading) {
    return <LoadingSpinner />;
  }

  const categoryStats = getCategoryStats();
  const totalAmount = getTotalAmount();
  const averageAmount = getAverageAmount();
  const monthlyTrend = getMonthlyTrend();

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Reports & Analytics</h1>
          <p className="mt-1 text-sm text-gray-500">
            View and export expense reports.
          </p>
        </div>
        <button
          onClick={exportToCSV}
          className="btn btn-primary flex items-center gap-2"
        >
          <FiDownload className="h-4 w-4" />
          Export CSV
        </button>
      </div>

      {/* Filters */}
      <div className="card">
        <div className="card-body">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div>
              <label className="form-label">Period</label>
              <select
                value={selectedPeriod}
                onChange={(e) => setSelectedPeriod(e.target.value)}
                className="input"
              >
                <option value="month">This Month</option>
                <option value="year">This Year</option>
                <option value="all">All Time</option>
              </select>
            </div>
            {selectedPeriod === 'month' && (
              <div>
                <label className="form-label">Month</label>
                <select
                  value={selectedMonth}
                  onChange={(e) => setSelectedMonth(parseInt(e.target.value))}
                  className="input"
                >
                  {Array.from({ length: 12 }, (_, i) => (
                    <option key={i + 1} value={i + 1}>
                      {new Date(2024, i).toLocaleDateString('en-US', { month: 'long' })}
                    </option>
                  ))}
                </select>
              </div>
            )}
            <div>
              <label className="form-label">Year</label>
              <select
                value={selectedYear}
                onChange={(e) => setSelectedYear(parseInt(e.target.value))}
                className="input"
              >
                {Array.from({ length: 5 }, (_, i) => {
                  const year = new Date().getFullYear() - 2 + i;
                  return (
                    <option key={year} value={year}>
                      {year}
                    </option>
                  );
                })}
              </select>
            </div>
          </div>
        </div>
      </div>

      {/* Summary Cards */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="card">
          <div className="card-body">
            <div className="flex items-center">
              <div className="p-2 bg-primary-100 rounded-lg">
                <FiDollarSign className="h-6 w-6 text-primary-600" />
              </div>
              <div className="ml-4">
                <p className="text-sm font-medium text-gray-500">Total Expenses</p>
                <p className="text-2xl font-bold text-gray-900">${totalAmount.toFixed(2)}</p>
              </div>
            </div>
          </div>
        </div>

        <div className="card">
          <div className="card-body">
            <div className="flex items-center">
              <div className="p-2 bg-green-100 rounded-lg">
                <FiTrendingUp className="h-6 w-6 text-green-600" />
              </div>
              <div className="ml-4">
                <p className="text-sm font-medium text-gray-500">Average per Transaction</p>
                <p className="text-2xl font-bold text-gray-900">${averageAmount.toFixed(2)}</p>
              </div>
            </div>
          </div>
        </div>

        <div className="card">
          <div className="card-body">
            <div className="flex items-center">
              <div className="p-2 bg-blue-100 rounded-lg">
                <FiCalendar className="h-6 w-6 text-blue-600" />
              </div>
              <div className="ml-4">
                <p className="text-sm font-medium text-gray-500">Total Transactions</p>
                <p className="text-2xl font-bold text-gray-900">{getFilteredExpenses().length}</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Category Breakdown */}
      <div className="card">
        <div className="card-body">
          <h3 className="text-lg font-semibold mb-4 flex items-center gap-2">
            <FiPieChart className="h-5 w-5" />
            Category Breakdown
          </h3>
          {categoryStats.length === 0 ? (
            <div className="text-center py-8">
              <FiPieChart className="mx-auto h-12 w-12 text-gray-400" />
              <h3 className="mt-2 text-sm font-medium text-gray-900">No data</h3>
              <p className="mt-1 text-sm text-gray-500">
                No expenses found for the selected period.
              </p>
            </div>
          ) : (
            <div className="space-y-4">
              {categoryStats.map((category, index) => (
                <div key={category.name} className="flex items-center justify-between">
                  <div className="flex items-center gap-3">
                    <div
                      className="w-4 h-4 rounded-full"
                      style={{ backgroundColor: category.color }}
                    />
                    <div>
                      <p className="font-medium text-gray-900">{category.name}</p>
                      <p className="text-sm text-gray-500">{category.count} transactions</p>
                    </div>
                  </div>
                  <div className="text-right">
                    <p className="font-medium text-gray-900">${category.amount.toFixed(2)}</p>
                    <p className="text-sm text-gray-500">{category.percentage.toFixed(1)}%</p>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Monthly Trend */}
      <div className="card">
        <div className="card-body">
          <h3 className="text-lg font-semibold mb-4 flex items-center gap-2">
            <FiBarChart2 className="h-5 w-5" />
            Monthly Trend ({selectedYear})
          </h3>
          <div className="space-y-2">
            {monthlyTrend.months.map((month, index) => (
              <div key={month} className="flex items-center gap-4">
                <div className="w-16 text-sm text-gray-500">{month}</div>
                <div className="flex-1">
                  <div className="bg-gray-200 rounded-full h-2">
                    <div
                      className="bg-primary-600 h-2 rounded-full"
                      style={{
                        width: `${(monthlyTrend.amounts[index] / Math.max(...monthlyTrend.amounts)) * 100}%`
                      }}
                    />
                  </div>
                </div>
                <div className="w-20 text-sm text-gray-900 text-right">
                  ${monthlyTrend.amounts[index].toFixed(2)}
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};

export default Reports;
