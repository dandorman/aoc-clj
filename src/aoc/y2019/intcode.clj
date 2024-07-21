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
                      99 {:name :halt
                          :opcode 99
                          :params 0}})

(defn get-arg [{:keys [ip program]} param-modes idx]
  (let [param-mode (nth param-modes idx 0)
        value (nth program (+ ip (inc idx)))]
    (case param-mode
      0 {:mode :position :value (nth program value) :addr value}
      1 {:mode :immediate :value value}
      (throw (ex-info "invalid param mode" {:param-mode param-mode})))))

(defn parse-command [{:keys [ip program] :as state}]
  (let [[ones tens & param-modes] (-> program (nth ip) u/digits reverse)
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

(defmethod process-command* :halt
  [_ state]
  state)

(defmethod process-command* :default
  [command state]
  (throw (ex-info "invalid command" {:command command :state state})))

(defn process-command [{:keys [params] :as command} state]
  (let [state' (process-command* command state)]
    (update state' :ip + (inc params))))

(defn execute [program]
  (loop [{:keys [program ip] :as state} {:program program :ip 0}]
    (let [command (parse-command state)]
      (if (= (:name command) :halt)
        program
        (recur (process-command command state))))))
