(ns aoc.y2020.d08
  (:require [clojure.edn :as edn]
            [clojure.string :as str]))

(defmulti process-inst first)

(defmethod process-inst "nop"
  [_]
  [1 0])

(defmethod process-inst "acc"
  [[_ amt]]
  [1 (edn/read-string amt)])

(defmethod process-inst "jmp"
  [[_ jmp]]
  [(edn/read-string jmp) 0])

(defn ->program [input]
  (mapv #(str/split % #"\s+") input))

(defn run-inst [{:keys [program inst-ptr] :as state}]
  (let [inst (nth program inst-ptr)
        [jmp amt] (process-inst inst)]
    (-> state
        (update :inst-ptr + jmp)
        (update :acc + amt))))

(defn run-program [program]
  (->> {:program program :inst-ptr 0 :acc 0}
       (iterate run-inst)))

(defn part-1 [input]
  (let [program (->program input)]
    (->> program
         run-program
         (reduce (fn [seen? {:keys [acc inst-ptr]}]
                   (if (seen? inst-ptr)
                     (reduced acc)
                     (conj seen? inst-ptr)))
                 #{}))))

(defn terminates? [program]
  (->> program
       run-program
       (reduce (fn [seen? {:keys [acc inst-ptr program]}]
                 (cond
                   (<= (count program) inst-ptr) (reduced acc)
                   (seen? inst-ptr) (reduced nil)
                   :else (conj seen? inst-ptr)))
               #{})))

(defn part-2 [input]
  (let [program (->program input)
        variants (keep (fn [idx]
                         (let [[op _] (get program idx)]
                           (case op
                             "nop" (assoc-in program [idx 0] "jmp")
                             "jmp" (assoc-in program [idx 0] "nop")
                             nil)))
                       (range (count program)))]
    (->> variants
         (keep terminates?)
         first)))
