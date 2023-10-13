(ns aoc.y2022.d11
  (:require
    [clojure.edn :as edn]
    [clojure.string :as str]))

(defn divisible-by? [n m]
  (zero? (mod n m)))

(defn parse-starting-items [starting-items]
  (let [[_ starting-items] (re-matches #"  Starting items: (.+)" starting-items)
        starting-items (edn/read-string (str "[" starting-items "]"))]
    starting-items))

(defn parse-operation [extra-worried? operation]
  (let [[_ [op] operand] (re-matches #"  Operation: new = old (.) (.+)" operation)
        op (get {\+ +' \* *'} op)
        operand (if (= operand "old") operand (edn/read-string operand))
        operation (if (= operand "old")
                    #(op % %)
                    #(op % operand))]
    (if extra-worried?
      operation
      (comp #(quot % 3) operation))))

(defn parse-test [lines]
  (into []
        (comp
          (map (partial re-find #"\d+$"))
          (map edn/read-string))
        lines))

(defn parse-monkey [extra-worried? lines]
  (let [[_ starting-items operation & test] lines
        starting-items (parse-starting-items starting-items)
        operation (parse-operation extra-worried? operation)
        test (parse-test test)]
    {:items starting-items
     :operation operation
     :test test
     :inspected 0}))

(defn parse-input
  ([input]
   (parse-input false input))
  ([extra-worried? input]
   (->> input
        str/split-lines
        (partition-by empty?)
        (take-nth 2)
        (mapv (partial parse-monkey extra-worried?)))))

(defn monkey-inspect [idx]
  (fn [monkeys]
    (let [{[test if-true if-false] :test :keys [items operation]} (nth monkeys idx)
          item (-> items first operation)
          item (mod item (transduce (comp (map :test) (map first)) * monkeys))
          target-monkey (if (divisible-by? item test) if-true if-false)
          #_#_[target-monkey item] (if (divisible-by? item test) [if-true test] [if-false item])]
      (-> monkeys
          (assoc-in [idx :items] (subvec items 1))
          (update-in [target-monkey :items] conj item)))))

(defn monkey-turn [monkeys idx]
  (let [monkeys (update-in monkeys [idx :inspected] + (count (get-in monkeys [idx :items])))]
    (->> monkeys
         (iterate (monkey-inspect idx))
         (drop-while #(seq (get-in % [idx :items])))
         first)))

(defn monkey-round [monkeys]
  (reduce monkey-turn monkeys (range (count monkeys))))

(defn monkey-business [monkeys]
  (->> monkeys
       (map :inspected)
       (sort-by identity >=)
       (take 2)
       (apply *)))

(defn part-1 [input]
  (->> input
       parse-input
       (iterate monkey-round)
       (drop 20)
       first
       monkey-business))

(defn part-2 [input]
  (->> input
       (parse-input true)
       (iterate monkey-round)
       (drop 10000)
       first
       monkey-business))
