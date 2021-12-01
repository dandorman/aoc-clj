(ns aoc.y2021.d01-test
  (:require [aoc.y2021.d01 :refer [parse-input part-1 part-2]]
            [aocd.core :as data]
            [clojure.test :refer [are deftest]]))

(def input (data/input 2021 1))

(deftest part-1-test
  (are [number depths] (= number (part-1 depths))
       7 [199 200 208 210 200 207 240 269 260 263]
       1688 (parse-input input)))

(deftest part-2-test
  (are [number depths] (= number (part-2 depths))
       5 [199 200 208 210 200 207 240 269 260 263]
       1728 (parse-input input)))
