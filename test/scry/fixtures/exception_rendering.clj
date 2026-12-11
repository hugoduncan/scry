(ns scry.fixtures.exception-rendering
  "Fixture namespace: tests whose exceptions carry hostile ex-data.

   scry must render these without hanging, overflowing the stack, or producing
   unbounded text, and must only render stacktraces for :error events."
  (:require
   [clojure.test :refer [deftest is]])
  (:import
   [clojure.lang ExceptionInfo]))

(deftest thrown-assertion-passes
  (is (thrown? ExceptionInfo (throw (ex-info "expected" {:k 1})))))

(deftest thrown-with-msg-fails
  (is (thrown-with-msg? ExceptionInfo #"other message"
                        (throw (ex-info "expected" {:k 1})))))

(defn- self-referential-atom
  []
  (let [a (atom nil)]
    (reset! a {:self a})
    a))

(deftest throws-cyclic-ex-data
  (throw (ex-info "boom" {:self (self-referential-atom)})))

(deftype Unprintable [])

(defmethod print-method Unprintable
  [_ _]
  (throw (RuntimeException. "print-method refuses")))

(deftest throws-unprintable-ex-data
  (throw (ex-info "unprintable boom" {:value (->Unprintable)})))

(deftest throws-large-ex-data
  (throw (ex-info "large boom" {:values (vec (range 100000))})))
