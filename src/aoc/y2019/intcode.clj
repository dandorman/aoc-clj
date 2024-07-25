(ns aoc.y2019.intcode
  (:require [aoc.util :as u]
            [clojure.edn :as edn]))

(defn parse-input
  [program]
  {:post [(vector? %) (every? int? %)]}
  (edn/read-string (str \[ program \])))

(def opcode->command {1 {:name :add
                         :opcode 1
                         :params 3}
                      2 {:name :multiply
                         :opcode 2
                         :params 3}
                      3 {:name :input
                         :opcode 3
                         :params 1}
                      4 {:name :output
                         :opcode 4
                         :params 1}
                      5 {:name :jump-if-true
                         :opcode 5
                         :params 2}
                      6 {:name :jump-if-false
                         :opcode 6
                         :params 2}
                      7 {:name :less-than
                         :opcode 7
                         :params 3}
                      8 {:name :equals
                         :opcode 8
                         :params 3}
                      9 {:name :adjust-relative-base
                         :opcode 9
                         :params 1}
                      99 {:name :halt
                          :opcode 99
                          :params 0}})

(defn get-arg [{:keys [ip program relative-base]} param-modes idx]
  (let [param-mode (nth param-modes idx 0)
        value (get program (+ ip (inc idx)))]
    (case param-mode
      0 {:mode :position :value (get program value 0) :addr value}
      1 {:mode :immediate :value value}
      2 {:mode :relative :value (get program (+ relative-base value) 0) :addr (+ relative-base value)}
      (throw (ex-info "invalid param mode" {:param-mode param-mode})))))

(defn parse-command [{:keys [ip program] :as state}]
  (let [[ones tens & param-modes] (-> program (get ip) u/digits reverse)
        opcode (+ ((fnil * 0) tens 10) ones)
        {:keys [params] :as command} (opcode->command opcode)
        args (mapv (partial get-arg state param-modes) (range params))]
    (assoc command :args args)))

(defmulti process-command* (fn [{:keys [name]} _] name))

(defmethod process-command* :add
  [{[{a :value} {b :value} {c :addr}] :args} state]
  (update state :program assoc c (+ a b)))

(defmethod process-command* :multiply
  [{[{a :value} {b :value} {c :addr}] :args} state]
  (update state :program assoc c (* a b)))

(defmethod process-command* :input
  [{[{addr :addr}] :args} {:keys [input-fn] :as state}]
  (update state :program assoc addr (input-fn)))

(defmethod process-command* :output
  [{[{value :value}] :args} {output-fn :output-fn :as state}]
  (output-fn value)
  state)

(defmethod process-command* :jump-if-true
  [{[{value :value} {addr :value}] :args} state]
  (cond-> state
          (not (zero? value))
          (assoc :ip addr)))

(defmethod process-command* :jump-if-false
  [{[{value :value} {addr :value}] :args} state]
  (cond-> state
          (zero? value)
          (assoc :ip addr)))

(defmethod process-command* :less-than
  [{[{a :value} {b :value} {addr :addr}] :args} state]
  (update state :program assoc addr (if (< a b) 1 0)))

(defmethod process-command* :equals
  [{[{a :value} {b :value} {addr :addr}] :args} state]
  (update state :program assoc addr (if (= a b) 1 0)))

(defmethod process-command* :adjust-relative-base
  [{[{value :value}] :args} state]
  (update state :relative-base + value))

(defmethod process-command* :halt
  [_ state]
  state)

(defmethod process-command* :default
  [command state]
  (throw (ex-info "invalid command" {:command command :state state})))

(defn process-command [{:keys [params] :as command} {ip :ip :as state}]
  (let [{ip' :ip :as state'} (process-command* command state)]
    (cond-> state' (= ip ip') (update :ip + (inc params)))))

(defn execute
  "Main entrypoint for running Intcode programs. The `program` parameter is a vector of ints.

  Accepts the following options:
  - `input`: the value to use as input for opcode 3
  - `input-fn`: invoked every time opcode 3 is called (defaults to `(constantly input)`)
  - `output-fn`: invoked every time opcode 4 is called (default is a no-op)"
  [program & {:keys [input input-fn output-fn] :as opts}]
  (let [program (persistent! (reduce #(assoc! %1 %2 (nth program %2)) (transient {}) (range (count program))))]
    (loop [state {:program program
                  :ip 0
                  :input-fn (or input-fn (constantly input))
                  :output-fn (or output-fn (fn [_]))
                  :relative-base 0}]
      (let [command (parse-command state)]
        (if (= (:name command) :halt)
          state
          (recur (process-command command state)))))))

(defn output
  "A convenience wrapper for `execute` that returns the last value called with opcode 4."
  [program & {:as opts}]
  (let [result (atom nil)]
    (execute program (assoc opts :output-fn (partial reset! result)))
    @result))

(defn accumulate-output
  "A convenience wrapper for `execute` that returns a vector of all the values written via opcode 4."
  [program & {:as opts}]
  (let [result (atom [])]
    (execute program (assoc opts :output-fn (partial swap! result conj)))
    @result))
