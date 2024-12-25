(ns aoc.y2024.d24
  (:require
    [aoc.util :as u]
    [clojure.math.combinatorics :as combo]
    [clojure.core.async :as a]
    [clojure.string :as str]
    [dom-top.core :refer [loopr]]))

(defn parse-initial-vals [lines]
  (reduce (fn [id->val line]
            (let [[id val] (str/split line #": ")]
              (assoc id->val id (= val "1"))))
          {}
          lines))

(defn parse-gates-and-wires [gates-and-wires]
  (reduce (fn [result line]
            (let [[_ in1 op in2 out] (re-matches #"(.+) (XOR|AND|OR) (.+) -> (.+)" line)]
              (-> result
                  (update :wires conj in1 in2 out)
                  (update :gates conj [op in1 in2 out]))))
          {:wires #{}
           :gates []}
          gates-and-wires))

(defn parse-input [input]
  (let [[initial-vals gates-and-wires] (u/contiguous-lines input)
        {:keys [gates wires]} (parse-gates-and-wires gates-and-wires)]
    {:initial-vals (parse-initial-vals initial-vals)
     :wires wires
     :gates gates}))

(defn and-gate [in1 in2 out]
  (a/go
    (let [in1-tap (a/tap (:mult in1) (a/chan 10))
          in2-tap (a/tap (:mult in2) (a/chan 10))
          in1' (a/<! in1-tap)
          in2' (a/<! in2-tap)]
      (if (and in1' in2')
        (a/>! (:chan out) true)
        (a/>! (:chan out) false)))))

(defn xor-gate [in1 in2 out]
  (a/go
    (let [in1-tap (a/tap (:mult in1) (a/chan 10))
          in2-tap (a/tap (:mult in2) (a/chan 10))
          in1' (a/<! in1-tap)
          in2' (a/<! in2-tap)]
      (if (or (and in1' (not in2'))
              (and (not in1') in2'))
        (a/>! (:chan out) true)
        (a/>! (:chan out) false)))))

(defn or-gate [in1 in2 out]
  (a/go
    (let [in1-tap (a/tap (:mult in1) (a/chan 10))
          in2-tap (a/tap (:mult in2) (a/chan 10))
          in1' (a/<! in1-tap)
          in2' (a/<! in2-tap)]
      (if (or in1' in2')
        (a/>! (:chan out) true)
        (a/>! (:chan out) false)))))

(defn bools->long [bools]
  (let [sb (reduce (fn [sb result]
                     (.append sb ({true \1 false \0} result)))
                   (StringBuilder.)
                   bools)]
    (Long/parseLong (str sb) 2)))

(defn part-1 [input]
  (let [{:keys [gates wires initial-vals]} (parse-input input)
        wires (map (fn [id]
                     (let [c (a/chan 10)]
                       {:id id
                        :chan c
                        :mult (a/mult c)}))
                   wires)
        id->wire (reduce (fn [m {id :id :as wire}]
                           (assoc m id wire))
                         {}
                         wires)
        result-mults (into []
                           (comp
                             (filter #(str/starts-with? (:id %) "z"))
                             (map #(a/tap (:mult %) (a/chan 10))))
                           (->> wires (sort-by :id) reverse))]
    (doseq [[op & wires] gates]
      (let [[in1 in2 out] (map id->wire wires)]
        (case op
          "AND" (and-gate in1 in2 out)
          "XOR" (xor-gate in1 in2 out)
          "OR" (or-gate in1 in2 out))))
    (doseq [[id val] initial-vals]
      (let [wire (id->wire id)]
        (a/go (a/>! (:chan wire) val))))
    (a/<!! (a/go-loop [n 0
                       results []]
             (if (= n (count result-mults))
               (bools->long results)
               (recur (inc n) (conj results (a/<! (nth result-mults n)))))))))

(defn solve [gates wires initial-vals]
  (let [wires (map (fn [id]
                     (let [c (a/chan 10)]
                       {:id id
                        :chan c
                        :mult (a/mult c)}))
                   wires)
        id->wire (reduce (fn [m {id :id :as wire}]
                           (assoc m id wire))
                         {}
                         wires)
        result-mults (into []
                           (comp
                             (filter #(str/starts-with? (:id %) "z"))
                             (map #(a/tap (:mult %) (a/chan 10))))
                           (->> wires (sort-by :id) reverse))]
    (doseq [[op & wires] gates]
      (let [[in1 in2 out] (map id->wire wires)]
        (case op
          "AND" (and-gate in1 in2 out)
          "XOR" (xor-gate in1 in2 out)
          "OR" (or-gate in1 in2 out))))
    (doseq [[id val] initial-vals]
      (let [wire (id->wire id)]
        (a/go (a/>! (:chan wire) val))))
    (a/<!! (a/go-loop [n 0
                       results []]
             (if (= n (count result-mults))
               (bools->long results)
               (recur (inc n) (conj results (a/<! (nth result-mults n)))))))))

(defn swap-gates [[_ _ _ a-out :as a] [_ _ _ b-out :as b]]
  [(assoc a 3 b-out)
   (assoc b 3 a-out)])

(defn long->init-vals [prefix size l]
  (let [binary-digits (-> l
                          Long/toBinaryString
                          reverse
                          vec)
        m (reduce (fn [m idx]
                    (assoc m
                      (format "%s%02d" prefix idx)
                      (if-let [digit (get binary-digits idx)]
                        ({\1 true \0 false} digit)
                        false)))
                  {}
                  (range size))]
    m))

(defn part-2 [input]
  (let [{:keys [gates wires initial-vals] :as woot} (parse-input input)
        indices (set (range 10 (count gates)))
        init-vals (merge (long->init-vals "x" 44 123)
                         (long->init-vals "y" 44 456))]
    (loopr [juice 10]
           [[a b] (combo/combinations indices 2)
            [c d] (combo/combinations (disj indices a b) 2)
            [e f] (combo/combinations (disj indices a b c d) 2)
            [g h] (combo/combinations (disj indices a b c d e f) 2)]
           (do
             (when (zero? juice) (throw (ex-info "out of juice" {})))
             (let [idx [a b c d e f g h]
                   x (->> idx
                          (map #(nth gates %))
                          (partition 2)
                          (mapcat (fn [[a b]] (swap-gates a b))))
                   gates (reduce (fn [g i]
                                   (assoc g (nth idx i) (nth x i)))
                                 gates
                                 (range (count idx)))]
               (println (solve gates wires init-vals)))))))

(comment
  (require 'hashp.core)
  (require '[aoc.util :as u])
  (let [in (u/input 2024 24 #_"example2")]
    (part-2 in)
    #_(parse-input in)))
